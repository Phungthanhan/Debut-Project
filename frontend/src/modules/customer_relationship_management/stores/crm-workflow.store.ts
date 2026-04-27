import { defineStore } from 'pinia';
import { ref, reactive } from 'vue';
import { crmWorkflowService, type AutomationNode } from '../services/crm-workflow.service';
import { useAppStore } from '@/stores/app.store';

export interface TreeNode extends AutomationNode {
  uiId: string;
  next?: TreeNode | null;
  falseNext?: TreeNode | null;
}

export const useCrmWorkflowStore = defineStore('crmWorkflow', () => {
  const appStore = useAppStore();
  
  // 🌟 THÊM EXIT SEGMENT VÀO ĐÂY
  const campaignInfo = ref({ 
    name: 'Kịch bản Mới', 
    description: '',
    triggerType: 'SEGMENT_JOINED', // 🌟 Đổi thành SEGMENT_JOINED
    triggerCondition: '', 
    exitSegmentId: null as number | null,
    isActive: false // 🌟 Thêm dòng này
  });
  const rootNode = ref<TreeNode | null>(null);
  
  const isLoading = ref(false);
  const isSaving = ref(false);

  // 🌟 DỮ LIỆU ĐỂ RENDER DROPDOWN
  const masterData = reactive({
    segments: [] as any[],
    emailTemplates: [] as any[],
    zaloTemplates: [] as any[]
  });

  const extractData = (res: any, fallbackValue: any) => {
    if (!res) return fallbackValue;
    if (Array.isArray(res)) return res;
    return res.data !== undefined ? res.data : (res.result !== undefined ? res.result : fallbackValue);
  };

  // Tải Master Data lúc mới vào trang
  const fetchMasterData = async () => {
    try {
      const [segRes, emailRes, zaloRes]: any = await Promise.all([
        crmWorkflowService.getSegments(),
        crmWorkflowService.getTemplates('EMAIL'),
        crmWorkflowService.getTemplates('ZALO')
      ]);
      masterData.segments = extractData(segRes, []);
      masterData.emailTemplates = extractData(emailRes, []);
      masterData.zaloTemplates = extractData(zaloRes, []);
    } catch (e) {
      console.error("Lỗi tải Master Data Workflow:", e);
    }
  };

  // --- THUẬT TOÁN: Chuyển Cây (Nested) -> Mảng (Flat) để gửi Backend ---
  // --- THUẬT TOÁN: Chuyển Cây (Nested) -> Mảng (Flat) để gửi Backend ---
  const flattenTree = (node: TreeNode | null, flatList: AutomationNode[]) => {
    if (!node) return null;
    
    const isNewNode = !node.id;
    const currentId = isNewNode ? node.uiId : String(node.id);
    
    // 🌟 SỬA ĐÚNG 2 TÊN BIẾN NÀY ĐỂ KHỚP VỚI CrmCampaignSaveRequest.java
    const flatNode: any = {
      id: node.id || undefined, 
      nodeType: node.nodeType,
      configJson: node.configJson,
      
      // ✅ Đổi 'nextNodeId' thành 'nextFrontendNodeId'
      nextFrontendNodeId: node.next ? (node.next.id ? String(node.next.id) : node.next.uiId) : null,
      
      // ✅ Đổi 'falseNextNodeId' thành 'falseNextFrontendNodeId'
      falseNextFrontendNodeId: node.falseNext ? (node.falseNext.id ? String(node.falseNext.id) : node.falseNext.uiId) : null,
      
      frontendId: currentId 
    };
    
    flatList.push(flatNode);
    
    if (node.next) flattenTree(node.next, flatList);
    if (node.falseNext) flattenTree(node.falseNext, flatList);
    
    return currentId;
  };

 const saveWorkflowAction = async (campaignId: number | 'new', isActivateMode: boolean) => {
    isSaving.value = true;
    try {
      const flatNodes: AutomationNode[] = [];
      flattenTree(rootNode.value, flatNodes);

      const entryNodeIdStr = rootNode.value 
        ? (rootNode.value.id ? String(rootNode.value.id) : rootNode.value.uiId) 
        : null;

      const payload = {
        name: campaignInfo.value.name,
        description: campaignInfo.value.description,
        triggerType: campaignInfo.value.triggerType,
        triggerCondition: campaignInfo.value.triggerCondition,
        exitSegmentId: campaignInfo.value.exitSegmentId,
        isActive: isActivateMode,
        entryFrontendNodeId: entryNodeIdStr, 
        nodes: flatNodes
      };

      // Lấy response từ Backend
      const res: any = await crmWorkflowService.saveCampaign(campaignId, payload);
      
      // 🌟 THUẬT TOÁN LẤY ID MỚI: Backend trả về { campaign: { id: ... }, nodes: [...] }
      const responseData = res.data?.result || res.data || res;
      const newCampaignId = responseData?.campaign?.id;

      return newCampaignId || true; // Trả về ID thật nếu có, không thì trả true
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || "Lỗi khi lưu Sơ đồ.");
      return false;
    } finally {
      isSaving.value = false;
    }
  };

  const createEmptyNode = (type: TreeNode['nodeType']): TreeNode => ({
    uiId: 'temp_' + Math.random().toString(36).substr(2, 9),
    nodeType: type,
    configJson: {}
  });

  const fetchCampaignDetail = async (id: number | string) => {
    // 1. Nếu là tạo mới
    if (id === 'new') {
      campaignInfo.value = { 
        name: 'Kịch bản Mới', 
        description: '', 
        triggerType: 'SEGMENT_JOINED', // 🌟 Đổi thành SEGMENT_JOINED
        triggerCondition: '', 
        exitSegmentId: null ,
        isActive: false
      };
      rootNode.value = createEmptyNode('TRIGGER');
      return;
    }

    isLoading.value = true;
    try {
      const res: any = await crmWorkflowService.getCampaignDetail(Number(id));
      
      // 🌟 BÓC VỎ 2 LỚP: data -> result -> (campaign, nodes)
      const rawBody = res.data || res;
      const payload = rawBody.result || rawBody;

      if (payload) {
        // 🌟 LẤY THÔNG TIN CAMPAIGN
        const camp = payload.campaign; 
        if (camp) {
          campaignInfo.value = { 
            name: camp.name || 'Không có tên', 
            description: camp.description || '',
            triggerType: camp.triggerType || 'SEGMENT_JOINED',
            triggerCondition: camp.triggerCondition || '',
            exitSegmentId: camp.exitSegmentId || null,
            isActive: camp.isActive || false
          };
        }

        // 🌟 DỰNG LẠI SƠ ĐỒ
        const nodesArr = payload.nodes || [];
        if (nodesArr.length > 0) {
          const nodeMap = new Map<string, TreeNode>(); // Dùng chuỗi làm chìa khóa
          
          // Bước 1: Cho tất cả vào Map
          nodesArr.forEach((n: AutomationNode) => {
            if (n.id) {
              const strId = String(n.id);
              nodeMap.set(strId, { ...n, uiId: strId });
            }
          });

          // Bước 2: Nối các mũi tên
          nodesArr.forEach((n: AutomationNode) => {
            if (n.id) {
              const treeNode = nodeMap.get(String(n.id));
              if (treeNode) {
                if (n.nextNodeId) treeNode.next = nodeMap.get(String(n.nextNodeId));
                if (n.falseNextNodeId) treeNode.falseNext = nodeMap.get(String(n.falseNextNodeId));
              }
            }
          });

          // Bước 3: Tìm gốc rễ
          if (camp && camp.entryNodeId) {
            rootNode.value = nodeMap.get(String(camp.entryNodeId)) || null;
          } else {
            // Cứu hộ: Nếu mất cội nguồn thì lấy bừa node TRIGGER làm gốc
            const triggerNode = nodesArr.find((n: AutomationNode) => n.nodeType === 'TRIGGER');
            rootNode.value = triggerNode && triggerNode.id ? (nodeMap.get(String(triggerNode.id)) || null) : null;
          }
        } else {
          rootNode.value = createEmptyNode('TRIGGER');
        }
      }
    } catch (error: any) {
      console.error("Lỗi tải kịch bản:", error);
      appStore.notifyError("Lỗi khi tải dữ liệu Kịch bản. Vui lòng kiểm tra F12.");
    } finally {
      isLoading.value = false;
    }
  };

  return {
    campaignInfo, rootNode, isLoading, isSaving, masterData,
    saveWorkflowAction, createEmptyNode, fetchCampaignDetail, fetchMasterData
  };
});