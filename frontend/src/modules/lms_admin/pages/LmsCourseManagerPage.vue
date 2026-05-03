<template>
  <div class="lms-course-page min-h-screen bg-gradient-to-br from-slate-50 via-indigo-50/30 to-sky-50/50 px-4 py-6 sm:px-6 lg:px-8"><div class="mx-auto max-w-[1500px]">
    <div class="mb-7 overflow-hidden rounded-[28px] border border-white/70 bg-white/90 shadow-xl shadow-indigo-100/60 backdrop-blur">
      <div class="flex flex-col gap-6 px-6 py-6 sm:flex-row sm:items-center sm:justify-between lg:px-8">
        <div class="min-w-0">
          <div class="mb-3 inline-flex items-center gap-2 rounded-full border border-indigo-100 bg-indigo-50 px-3 py-1 text-xs font-bold uppercase tracking-[0.2em] text-indigo-700">
            Internal LMS
          </div>
          <h1 class="text-2xl font-black tracking-tight text-slate-900 sm:text-3xl lg:text-4xl">Quản lý đào tạo nội bộ</h1>
          <p class="mt-3 max-w-2xl text-sm font-medium leading-6 text-slate-500 sm:text-base">
            Thiết lập khóa học, bài giảng, bài kiểm tra và chứng chỉ cho nhân viên nội bộ.
          </p>
        </div>
        <div class="flex items-center gap-3">
          <el-button size="large" class="!rounded-2xl !h-14 !font-bold px-6 !text-indigo-700 !bg-indigo-50 !border-indigo-100 hover:!bg-indigo-100 transition-colors" @click="router.push({ name: 'AdminLmsQA' })">
            Quản lý Hỏi đáp
          </el-button>
          <el-button type="primary" size="large" class="!h-12 !rounded-2xl !border-none !bg-indigo-600 !px-6 !font-bold shadow-lg shadow-indigo-500/25 transition-all hover:-translate-y-0.5 hover:!bg-indigo-700 hover:shadow-xl hover:shadow-indigo-500/30" @click="openCreateCourseModal">
            <span class="mr-2">+</span> Thêm Khóa học
          </el-button>
        </div>
      </div>

      <div class="mb-7 rounded-[24px] border border-white/80 bg-white/95 p-5 shadow-lg shadow-slate-200/60 backdrop-blur">
        <div class="grid grid-cols-1 gap-4 lg:grid-cols-12">
          <div class="lg:col-span-6">
            <label class="lms-field-label">Tìm kiếm</label>
            <el-input v-model="searchQuery" placeholder="Tìm kiếm theo tên khóa học..." class="lms-control" size="large" clearable />
          </div>
          <div class="lg:col-span-3">
            <label class="lms-field-label">Danh mục</label>
            <el-select v-model="filterCategory" placeholder="Tất cả danh mục" class="lms-control w-full" size="large" clearable>
              <el-option label="Tất cả danh mục" value="" />
              <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </div>
          <div class="lg:col-span-3">
            <label class="lms-field-label">Trạng thái</label>
            <el-select v-model="filterStatus" placeholder="Tất cả trạng thái" class="lms-control w-full" size="large" clearable>
              <el-option label="Tất cả trạng thái" value="" />
              <el-option label="Bản Nháp (DRAFT)" value="DRAFT" />
              <el-option label="Đang chạy" value="PUBLISHED" />
              <el-option label="Đã Ẩn (HIDDEN)" value="HIDDEN" />
            </el-select>
          </div>
        </div>
      </div>

      <div class="rounded-[28px] border border-white/80 bg-white/80 p-4 shadow-xl shadow-slate-200/60 sm:p-5">
        <div class="course-grid grid grid-cols-1 gap-5 md:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-4" v-loading="store.isLoading">
          <CourseCard 
            v-for="course in paginatedCourses" 
            :key="course.id" 
            :course="course" 
            @edit="openEditCourseModal" 
            @manage-lessons="openLessonManager" 
            @manage-quiz="openQuizManager" 
            @publish="handlePublishCourse" 
            @hide="handleHideCourse" 
            @manage-certificate="openCertificateManager" 
            @delete="handleDeleteCourse"
          />
        </div>
        <el-empty v-if="!store.isLoading && filteredCourses.length === 0" description="Không tìm thấy khóa học nào phù hợp với bộ lọc!" class="py-16" />
        <div v-if="filteredCourses.length > 0" class="flex justify-end pt-6 mt-4 border-t border-slate-100">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[8, 12, 24, 48]" 
            layout="total, sizes, prev, pager, next, jumper"
            :total="filteredCourses.length"
          />
        </div>
      </div>
    </div>

    <CourseFormModal v-model:visible="showCourseModal" :is-edit-mode="isEditMode" :form="courseForm" :submitting="store.isSubmitting" :categories="categories" @save="handleSaveCourse" @close="closeCourseModal" />

    <el-drawer v-model="showLessonDrawer" :title="`Bài giảng: ${selectedCourse?.title}`" size="650px" class="lesson-drawer !p-0 rounded-l-[calc(var(--radius)+10px)]" @close="cancelEditLesson">
      <div class="h-full flex flex-col">
        <div class="border-b border-slate-100 p-6 transition-colors duration-300" :class="isEditLessonMode ? 'bg-indigo-50/90 border-indigo-200' : 'bg-white'">
          <div class="flex items-center justify-between mb-4">
            <h4 class="font-black text-base flex items-center gap-2" :class="isEditLessonMode ? 'text-indigo-800' : 'text-slate-800'">
              <span v-if="isEditLessonMode" class="animate-pulse"></span><span v-else>+</span>
              {{ isEditLessonMode ? "Chỉnh sửa bài giảng" : "Thêm bài giảng mới" }}
            </h4>
            <el-button v-if="isEditLessonMode" size="small" type="danger" plain class="!rounded-lg" @click="cancelEditLesson">Hủy sửa</el-button>
          </div>

          <div class="space-y-3">
            <el-radio-group v-model="lessonForm.content_type" size="large" class="w-full flex custom-radio-group">
              <el-radio-button label="VIDEO" class="flex-1 !mr-0">Video</el-radio-button>
              <el-radio-button label="ARTICLE" class="flex-1 !mr-0">Bài đọc</el-radio-button>
              <el-radio-button label="PDF" class="flex-1 !mr-0">PDF</el-radio-button>
            </el-radio-group>

            <el-input v-model="lessonForm.title" placeholder="Tiêu đề bài giảng (Ví dụ: Bài 1: Tổng quan)" size="large" />
            <el-input v-if="lessonForm.content_type === 'VIDEO'" v-model="lessonForm.video_url" placeholder="Dán Link Video (Youtube) tại đây..." size="large" />

            <div v-if="lessonForm.content_type === 'PDF'" class="space-y-2 rounded-2xl border border-slate-100 bg-slate-50 p-4">
              <label class="block text-xs font-bold text-slate-500 uppercase">Tải lên file PDF</label>
              <div v-if="lessonForm.attachment_url" class="mb-3 p-3 bg-emerald-50 border border-emerald-200 rounded-lg flex items-center justify-between">
                <span class="text-xs font-bold text-emerald-700 flex items-center gap-2"><span class="text-lg"></span> Đã đính kèm tài liệu</span>
                <a :href="lessonForm.attachment_url" target="_blank" class="text-xs font-bold text-blue-600 hover:underline">Xem file hiện tại</a>
              </div>
              <el-upload class="w-full" drag action="#" :auto-upload="false" accept=".pdf" @change="handlePdfUpload">
                <div class="text-3xl mb-2 text-indigo-400">PDF</div>
                <div class="el-upload__text text-sm">Kéo thả file PDF vào đây hoặc <em>Bấm để chọn file mới (Sẽ ghi đè file cũ)</em></div>
              </el-upload>
              <div class="text-center text-xs font-bold text-slate-400 my-2">HOẶC DÁN LINK VÀO BÊN DƯỚI</div>
              <el-input v-model="lessonForm.attachment_url" placeholder="Dán Link PDF trực tiếp..." size="large" />
            </div>

            <div v-if="lessonForm.content_type === 'ARTICLE'" class="space-y-3">
              <el-upload class="w-full" action="#" :auto-upload="false" accept=".docx" :show-file-list="false" @change="handleDocxUpload">
                <el-button type="primary" plain class="w-full !rounded-xl !border-dashed !h-12 !border-2">Tải file Word (.docx) để tự động điền giáo trình</el-button>
              </el-upload>
              <el-input v-model="lessonForm.content" type="textarea" :rows="8" placeholder="Hoặc gõ/soạn thảo nội dung bài học tại đây (Hỗ trợ mã HTML)..." class="!rounded-xl" />
            </div>

            <div class="flex justify-end pt-2">
              <el-button type="primary" @click="handleSaveLesson" :loading="store.isSubmitting" class="!border-none self-end !rounded-xl !h-12 !font-bold px-6 transition-all" :class="isEditLessonMode ? '!bg-indigo-700 hover:!bg-indigo-800 shadow-lg' : '!bg-indigo-600'">
                {{ isEditLessonMode ? "Cập nhật bài giảng" : "Thêm vào giáo trình" }}
              </el-button>
            </div>
          </div>
        </div>

        <div class="flex-1 overflow-y-auto p-6 space-y-4 custom-scrollbar">
          <p class="text-xs font-bold text-slate-400 uppercase tracking-widest text-center mb-4">Mẹo: Kéo thả (Drag & Drop) để đổi thứ tự</p>
          
          <div v-for="(lesson, index) in store.currentLessons as Lesson[]" :key="lesson.id" draggable="true" @dragstart="onDragStart($event, index)" @dragover.prevent @dragenter.prevent @drop="onDrop($event, index)" class="lesson-row group flex items-center justify-between rounded-2xl border border-slate-100 bg-white p-4 shadow-sm transition-all duration-300 hover:border-indigo-200 hover:shadow-md sm:p-5 cursor-move" :class="{ 'border-indigo-400 bg-indigo-50/30': editingLessonId === lesson.id, 'opacity-40 border-dashed border-2 border-indigo-400': dragIndex === index }">
            <div class="flex items-center gap-4 flex-1 cursor-grab" @click="openEditLesson(lesson)">
              <div class="text-slate-300 hover:text-indigo-500 font-bold text-xl px-1">⋮⋮</div>
              <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl border border-indigo-100 bg-indigo-50 text-sm font-black text-indigo-600">
                {{ lesson.order_index || index + 1 }}
              </div>
              <div class="flex-1">
                <p class="font-extrabold text-slate-800 text-sm line-clamp-1 flex items-center gap-2" :title="lesson.title">
                  <span class="text-[10px] px-2 py-0.5 rounded-md font-bold uppercase tracking-wider shadow-inner" :class="{'bg-blue-100 text-blue-600': lesson.content_type === 'VIDEO','bg-emerald-100 text-emerald-600': lesson.content_type === 'ARTICLE','bg-red-100 text-red-600': lesson.content_type === 'PDF'}">
                    {{ lesson.content_type || "VIDEO" }}
                  </span>
                  {{ lesson.title }}
                </p>
              </div>
            </div>
            
            <div class="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
              <el-button type="success" text size="small" class="!rounded-xl !px-3 !font-bold" title="Xem thử" @click.stop="openPreview(lesson)"> Xem</el-button>
              <el-button type="primary" text size="small" class="!rounded-xl !px-3 !font-bold" @click.stop="openEditLesson(lesson)">Sửa</el-button>
              <el-button type="danger" text size="small" class="!rounded-xl !px-3 !font-bold" @click.stop="handleDeleteLesson(lesson)">Xóa</el-button>
            </div>
          </div>
          <el-empty v-if="store.currentLessons.length === 0" description="Khóa học này chưa có bài giảng nào." :image-size="100" />
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="showPreviewModal" :title="`Xem trước: ${previewLesson?.title}`" width="800px" append-to-body destroy-on-close class="!rounded-3xl custom-dialog">
      <div class="bg-slate-50 rounded-2xl border border-slate-200 overflow-hidden" style="min-height: 400px;">
        <iframe v-if="previewLesson?.content_type === 'VIDEO'" :src="getEmbedUrl(previewLesson?.video_url)" class="w-full h-[450px]" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>
        
        <iframe v-else-if="previewLesson?.content_type === 'PDF'" :src="previewLesson?.attachmentUrl || previewLesson?.attachment_url" class="w-full h-[600px]"></iframe>
        
        <div v-else-if="previewLesson?.content_type === 'ARTICLE'" v-html="previewLesson?.content" class="p-6 bg-white overflow-y-auto max-h-[600px]"></div>
      </div>
    </el-dialog>

    <el-dialog v-model="showQuizDrawer" :title="`Cấu hình Bài Thi: ${selectedCourse?.title}`" width="min(1220px, 96vw)" top="4vh" destroy-on-close append-to-body class="custom-quiz-dialog rounded-2xl shadow-2xl">
      <div class="flex flex-col" style="height: 80vh" v-loading="store.isLoading">
        <div class="mx-6 mt-6 mb-4 shrink-0 rounded-3xl border border-indigo-100 bg-indigo-50/60 p-5">
            <div class="flex justify-between items-center mb-4">
              <h3 class="flex items-center gap-2 text-base font-black text-indigo-900">
                Cấu hình bài kiểm tra và quy tắc bốc câu hỏi
              </h3>
              <el-alert v-if="isNotEnoughQuestions" title=" Cảnh báo: Kho ngân hàng không đủ số lượng câu hỏi để bốc ngẫu nhiên!" type="error" show-icon :closable="false" class="!w-auto !py-1 !px-3" />
            </div>
            
          <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-6">
            <div class="quiz-config-item"><label class="lms-field-label">Thời gian (Phút)</label><el-input-number v-model="quizForm.time_limit_minutes" :min="1" class="w-full !rounded-xl" size="large" /></div>
            <div class="quiz-config-item"><label class="lms-field-label">Điểm đậu (%)</label><el-input-number v-model="quizForm.pass_score" :min="1" :max="100" class="w-full !rounded-xl" size="large" /></div>
            <div class="quiz-config-item"><label class="lms-field-label !text-indigo-600">Tổng số câu hỏi</label><el-input-number v-model="quizForm.total_questions" :min="1" class="w-full !rounded-xl" size="large" /></div>
            <div class="quiz-config-item">
              <label class="lms-field-label">Độ khó bốc</label>
              <el-select v-model="quizForm.target_levels" multiple placeholder="Tất cả..." class="w-full !rounded-xl" size="large" collapse-tags max-collapse-tags="1"><el-option label="Dễ" value="EASY" /><el-option label="Trung bình" value="MEDIUM" /><el-option label="Khó" value="HARD" /></el-select>
            </div>
            <div class="quiz-config-item">
              <label class="lms-field-label">Loại câu hỏi bốc</label>
              <el-select v-model="quizForm.target_question_types" multiple placeholder="Tất cả..." class="w-full !rounded-xl" size="large" collapse-tags max-collapse-tags="1"><el-option label="1 Đáp án" value="SINGLE_CHOICE" /><el-option label="Nhiều đáp án" value="MULTIPLE_CHOICE" /><el-option label="Tự luận" value="ESSAY" /></el-select>
            </div>
            <div class="quiz-config-item"><label class="lms-field-label !text-purple-600" title="Số lượng câu Tự luận sẽ được bốc">Tự luận Random</label><el-input-number v-model="quizForm.target_essay_count" :min="0" :max="quizForm.total_questions" class="w-full !rounded-xl" size="large" /></div>
          </div>
        </div>

        <div class="mx-6 mb-4 flex shrink-0 flex-col gap-3 rounded-3xl bg-slate-900 px-5 py-4 text-white shadow-md sm:flex-row sm:items-center sm:justify-between">
          <div class="flex items-center gap-2"><span class="font-black">Trạng thái bài kiểm tra</span></div>
          <div class="grid grid-cols-1 gap-2 text-sm font-medium sm:grid-cols-3">
            <div class="rounded-2xl bg-slate-800 px-3 py-2">Tổng:<span class="font-black text-white text-base ml-1">{{ quizForm.total_questions }}</span></div>
            <div class="rounded-2xl border border-indigo-500/30 bg-indigo-600/30 px-3 py-2 text-indigo-200">Đã ghim:<span class="font-black text-indigo-400 text-base ml-1">{{ quizForm.questions.length }}</span></div>
            <div class="rounded-2xl border border-amber-500/30 bg-amber-500/20 px-3 py-2 text-amber-200">Sẽ bốc random thêm:<span class="font-black text-amber-400 text-base ml-1">{{ Math.max(0, quizForm.total_questions - quizForm.questions.length) }}</span></div>
          </div>
        </div>

        <div class="flex min-h-0 flex-1 flex-col overflow-hidden border-t border-slate-200 bg-white">
          <el-tabs v-model="activeQuizTab" class="custom-quiz-tabs flex h-full flex-col px-6">
            <el-tab-pane name="bank">
              <template #label><span class="flex items-center gap-2 px-2 py-1 text-base font-bold">Chọn từ Ngân hàng</span></template>
              <div class="flex h-full flex-col overflow-hidden rounded-b-2xl rounded-tr-2xl border border-slate-200 bg-slate-50">
                <div class="grid shrink-0 grid-cols-1 gap-3 border-b border-slate-200 bg-white p-4 md:grid-cols-12">
                  <el-input v-model="bankSearch.keyword" placeholder="Tìm nội dung câu hỏi..." class="md:col-span-6" clearable @keyup.enter="handleSearchBank" @clear="handleSearchBank" />
                  <el-select v-model="bankSearch.level" placeholder="Độ khó" class="md:col-span-2" clearable @change="handleSearchBank"><el-option label="Dễ" value="EASY" /><el-option label="Trung bình" value="MEDIUM" /><el-option label="Khó" value="HARD" /></el-select>
                  <el-select v-model="bankSearch.questionType" placeholder="Loại câu hỏi" class="md:col-span-4" clearable @change="handleSearchBank"><el-option label="1 Đáp án" value="SINGLE_CHOICE" /><el-option label="Nhiều đáp án" value="MULTIPLE_CHOICE" /><el-option label="Tự luận" value="ESSAY" /></el-select>
                </div>
                <div class="flex-1 overflow-y-auto p-4 custom-scrollbar" v-loading="store.isBankLoading">
                  <div v-if="store.bankQuestions.length === 0" class="flex h-full flex-col items-center justify-center opacity-60"><p class="font-medium text-slate-500">Không tìm thấy câu hỏi nào phù hợp trong kho thuộc Chủ đề này.</p></div>
                  <div v-else class="space-y-3">
                    <div v-for="q in store.bankQuestions" :key="q.id" class="question-bank-row grid grid-cols-1 gap-4 rounded-2xl border border-slate-200 bg-white p-4 shadow-sm transition-all hover:border-indigo-300 hover:shadow-md md:grid-cols-[1fr_auto]">
                      <div class="flex-1">
                        <div class="flex flex-wrap items-center gap-2 mb-1.5">
                          <el-tag size="small" 
                            :type="q.level === 'EASY' ? 'success' : q.level === 'MEDIUM' ? 'warning' : q.level === 'HARD' ? 'danger' : 'info'" 
                            effect="plain" round class="font-bold">
                            {{ q.level === "EASY" ? "Dễ" : q.level === "MEDIUM" ? "TB" : q.level === "HARD" ? "Khó" : "Chưa PL" }}
                          </el-tag>
                          
                          <span class="text-xs font-bold text-slate-400 bg-slate-100 px-2 py-0.5 rounded-full">
                            {{ getCategoryNameById(q.categoryId || (q as any).category_id) }}
                          </span>

                          <span v-if="q.questionType === 'SINGLE_CHOICE' || (q as any).question_type === 'SINGLE_CHOICE'" 
                                class="text-xs font-bold text-blue-600 bg-blue-100 px-2 py-0.5 rounded-full">
                            1 Đáp án
                          </span>
                          
                          <span v-if="q.questionType === 'MULTIPLE_CHOICE' || (q as any).question_type === 'MULTIPLE_CHOICE'" 
                                class="text-xs font-bold text-amber-600 bg-amber-100 px-2 py-0.5 rounded-full">
                            Nhiều đáp án
                          </span>
                          
                          <span v-if="q.questionType === 'ESSAY' || (q as any).question_type === 'ESSAY'" 
                                class="text-xs font-bold text-purple-600 bg-purple-100 px-2 py-0.5 rounded-full flex items-center gap-1">
                            Tự luận ({{ (q.gradingMode || (q as any).grading_mode) === "AUTO_PASS" ? "Tự động đạt" : "Quản lý chấm" }})
                          </span>
                        </div>
                        <p class="font-bold text-slate-800 line-clamp-2 text-sm" :title="q.content">{{ q.content }}</p>
                      </div>
                      <div class="shrink-0 flex items-center">
                        <el-button v-if="isQuestionAlreadyPinned(q.content)" disabled size="small" class="!rounded-lg !bg-slate-100 !text-slate-400 !font-bold !border-slate-200">Đã ghim</el-button>
                        <el-button v-else type="primary" plain size="small" class="!rounded-lg !font-bold" @click="pickQuestionFromBank(q)">Chọn</el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane name="fixed">
              <template #label><span class="font-bold text-base px-2 py-1 flex items-center gap-2">Đã ghim cố định<span class="bg-indigo-100 text-indigo-700 text-xs px-2 py-0.5 rounded-full ml-1">{{ quizForm.questions.length }}</span></span></template>
              <div class="custom-scrollbar h-full space-y-5 overflow-y-auto rounded-b-2xl rounded-tr-2xl border border-slate-200 bg-slate-50 p-4">
                <div v-for="(q, qIndex) in quizForm.questions" :key="qIndex" class="fixed-question-card relative rounded-3xl border border-slate-200 bg-white p-5 shadow-sm transition-colors hover:border-indigo-300 sm:p-6" :class="{ 'opacity-80 bg-slate-100': q.fromBank }">
                  <div class="absolute -left-3 -top-3 flex h-10 w-10 items-center justify-center rounded-2xl border-4 border-white bg-indigo-600 text-lg font-black text-white shadow-md">{{ qIndex + 1 }}</div>
                  <div class="absolute top-4 right-4 z-10 flex gap-2">
                    <span v-if="q.fromBank" class="text-[10px] font-bold bg-emerald-100 text-emerald-600 px-2 py-1 rounded-full uppercase tracking-wider flex items-center">Câu hỏi từ Kho (Chỉ xem)</span>
                    <el-button type="danger" text class="!rounded-xl !px-3 !font-bold" @click="removeQuestion(qIndex)">Xóa</el-button>
                  </div>
                  <div class="mb-4 pr-0 lg:pr-32">
                    <el-radio-group v-model="q.question_type" class="w-full flex" @change="handleTypeChange(qIndex)" :disabled="q.fromBank">
                      <el-radio-button value="SINGLE_CHOICE" class="flex-1 text-center">1 Đáp án đúng</el-radio-button>
                      <el-radio-button value="MULTIPLE_CHOICE" class="flex-1 text-center">Nhiều đáp án</el-radio-button>
                      <el-radio-button value="ESSAY" class="flex-1 text-center">Tự luận</el-radio-button>
                    </el-radio-group>
                  </div>
                  <el-input v-model="q.content" type="textarea" :rows="3" placeholder="Nhập nội dung câu hỏi cố định..." class="mb-4 !text-lg font-bold" :disabled="q.fromBank" />
                  <div v-if="q.question_type !== 'ESSAY'" class="ml-0 space-y-3 border-l-2 border-slate-100 pl-4 sm:ml-6 sm:pl-6">
                    <div v-for="(opt, oIndex) in q.options" :key="oIndex" class="flex items-center gap-3 group relative">
                      <el-radio v-if="q.question_type === 'SINGLE_CHOICE'" v-model="q.correctIndex" :label="oIndex" size="large" class="!mr-0 z-10" @change="markCorrectOption(qIndex, Number(oIndex))" :disabled="q.fromBank"><span class="sr-only">Đáp án đúng</span></el-radio>
                      <el-checkbox v-else v-model="opt.is_correct" size="large" class="z-10" :disabled="q.fromBank"></el-checkbox>
                      <el-input v-model="opt.content" placeholder="Nội dung đáp án..." class="flex-1" :class="{'correct-option-input': q.question_type === 'SINGLE_CHOICE' ? oIndex === q.correctIndex : opt.is_correct}" :disabled="q.fromBank" />
                      <el-button v-if="!q.fromBank" type="danger" text circle size="small" class="opacity-0 group-hover:opacity-100 transition-opacity" @click="removeOption(qIndex, Number(oIndex))">Xóa</el-button>
                      <span v-if="opt.is_correct" class="absolute -left-1 text-[9px] bg-green-500 text-white px-1.5 py-0.5 rounded font-bold uppercase z-20 pointer-events-none">Đúng</span>
                    </div>
                    <el-button v-if="!q.fromBank" type="primary" plain size="small" class="mt-3 !rounded-lg" @click="addOption(qIndex)">Thêm đáp án</el-button>
                  </div>
                  <div v-if="q.question_type === 'ESSAY'" class="mt-2 p-4 rounded-xl border animate-fade-in" :class="q.fromBank ? 'bg-slate-200 border-slate-300' : 'bg-indigo-50/50 border-indigo-100'">
                    <label class="block text-xs font-bold text-indigo-700 mb-1.5 uppercase tracking-wider">Chế độ chấm điểm <span class="text-red-500">*</span></label>
                    <el-select v-model="q.gradingMode" class="w-full !rounded-xl mb-4" :disabled="q.fromBank"><el-option label="Tự động (Nhân viên nhập ký tự là qua)" value="AUTO_PASS" /><el-option label="Quản lý chấm (Thủ công)" value="MANUAL" /></el-select>
                    <label class="block text-xs font-bold text-indigo-700 mb-1.5 uppercase tracking-wider">Đáp án mẫu / Tiêu chí chấm điểm</label>
                    <el-input v-model="q.explanation" type="textarea" :rows="2" placeholder="Nhập đáp án mẫu để chuyên gia dựa vào đó cho điểm..." :disabled="q.fromBank" />
                  </div>
                </div>
                <el-button class="w-full !border-dashed !border-2 !border-indigo-300 !text-indigo-600 !bg-white hover:!bg-indigo-50 !rounded-2xl !py-8 hover:!border-indigo-400 font-bold text-lg transition-all" @click="addQuestion"><span class="mr-3 text-2xl">+</span> Tạo câu hỏi thủ công (Tự gõ tay)</el-button>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 pt-3 px-6 pb-2">
          <el-button @click="showQuizDrawer = false" class="!rounded-xl h-11 px-6 font-bold text-slate-500">Hủy bỏ</el-button>
          <el-button type="primary" @click="handleSaveQuiz" :loading="store.isSubmitting" class="!rounded-xl !h-11 !font-black !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-lg shadow-indigo-500/30 px-8 text-base transition-all hover:-translate-y-0.5">Lưu Cấu Hình Bài Thi</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from "vue";
import { useLmsAdminStore } from "../stores/lms-admin.store";
import { ElMessage, ElMessageBox, ElLoading } from "element-plus";
import * as mammoth from "mammoth";
import request from "@/shared/services/request";
import CourseCard from "../components/CourseCard.vue";
import CourseFormModal from "../components/CourseFormModal.vue";
import { useRouter } from "vue-router";

const router = useRouter();
const store = useLmsAdminStore();

// --- UI States ---
const currentPage = ref(1);
const pageSize = ref(8); 
const dragIndex = ref<number | null>(null);
const searchQuery = ref("");
const filterCategory = ref<number | "">("");
const filterStatus = ref("");
const categories = ref<any[]>([]);
const showCourseModal = ref(false);
const isEditMode = ref(false);
const showLessonDrawer = ref(false);
const showQuizDrawer = ref(false);
const selectedCourse = ref<any>(null);
const isEditLessonMode = ref(false);
const editingLessonId = ref<number | null>(null);
const showPreviewModal = ref(false);
const previewLesson = ref<any>(null);

// --- HÀM XỬ LÝ XEM TRƯỚC (PREVIEW) ---
const openPreview = (lesson: any) => {
  previewLesson.value = lesson;
  showPreviewModal.value = true;
};

const getEmbedUrl = (url: string) => {
  if (!url) return '';
  const match = url.match(/(?:youtu\.be\/|youtube\.com\/(?:embed\/|v\/|watch\?v=|watch\?.+&v=))([^&?]+)/);
  return match ? `https://www.youtube.com/embed/${match[1]}` : url;
};

const handleDeleteCourse = async (courseId: number) => {
  try {
    await ElMessageBox.confirm(
      "Bạn có chắc chắn muốn xóa VĨNH VIỄN khóa học này? Mọi bài giảng và cấu hình bài thi bên trong sẽ bị xóa theo.", 
      "Cảnh báo Xóa nguy hiểm", 
      { confirmButtonText: "Xóa vĩnh viễn", cancelButtonText: "Hủy", type: "error", center: true }
    );
    
    // Gọi store để xóa (Đảm bảo store của bạn đã có hàm deleteCourse)
    await store.deleteCourse(courseId);
    ElMessage.success("Đã xóa khóa học thành công!");
  } catch (e) {
    // User bấm hủy
  }
};

// --- HÀM XỬ LÝ KÉO THẢ (DRAG & DROP) ---
const onDragStart = (e: DragEvent, index: number) => {
  dragIndex.value = index;
  e.dataTransfer?.setData("text/plain", index.toString());
};

const onDrop = async (e: DragEvent, dropIndex: number) => {
  if (dragIndex.value === null || dragIndex.value === dropIndex) {
    dragIndex.value = null;
    return;
  }
  const lessons = [...store.currentLessons];
  const draggedItem = lessons.splice(dragIndex.value, 1)[0];
  if (draggedItem) {
    lessons.splice(dropIndex, 0, draggedItem);
    store.currentLessons = lessons;

    const lessonIds = lessons.map((l: any) => l.id);
    await store.reorderLessons(selectedCourse.value.id, lessonIds);
  }
  dragIndex.value = null;
};

// Lọc và sắp xếp khóa học
const filteredCourses = computed(() => {
  if (!store.courses) return [];

  return [...store.courses]
    .sort((a, b) => b.id - a.id) 
    .filter((course: any) => {
      const catId = course.categoryId || course.category_id;
      const matchSearch = course.title.toLowerCase().includes(searchQuery.value.toLowerCase());
      const matchCategory = filterCategory.value === "" || catId == filterCategory.value;
      const matchStatus = filterStatus.value === "" || course.status === filterStatus.value;
      return matchSearch && matchCategory && matchStatus;
    })
    .map((course: any) => {
      const catId = course.categoryId || course.category_id;
      const matchedCategory = categories.value.find((c) => c.id == catId);
      return {
        ...course,
        category_name: matchedCategory ? matchedCategory.name : "Chưa phân loại",
      };
    });
});

//  LOGIC CẮT MẢNG CHO PHÂN TRANG
const paginatedCourses = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredCourses.value.slice(start, end);
});

// Tab & Search Bank
const activeQuizTab = ref("fixed");
const bankSearch = reactive({ keyword: "", level: "", questionType: "" });

// Forms
const courseForm = reactive({ id: 0, title: "", description: "", is_mandatory: false, thumbnailUrl: "", status: "DRAFT", category_id: null, completion_condition: 90 });
const lessonForm = reactive({ title: "", content_type: "VIDEO", video_url: "", content: "", attachment_url: "" });
const quizForm = reactive({ time_limit_minutes: 15, pass_score: 80, total_questions: 10, target_essay_count: 0, target_levels: [] as string[], target_question_types: [] as string[], questions: [] as any[] });

interface Lesson { id: number; title: string; video_url: string; order_index: number; content_type: string; content?: string; }

const fetchCategories = async () => {
  try {
    const res: any = await request.get("/admin/lms/categories");
    if (res.code === 1000) categories.value = res.result;
  } catch (e) {}
};

onMounted(() => {
  store.fetchCourses();
  fetchCategories();
});

watch([searchQuery, filterCategory, filterStatus], () => {
  currentPage.value = 1;
});

// --- Course & Lesson Handlers ---
const openCreateCourseModal = () => {
  isEditMode.value = false;
  Object.assign(courseForm, { id: 0, title: "", description: "", is_mandatory: false, thumbnailUrl: "", status: "DRAFT", category_id: null, completion_condition: 90 });
  showCourseModal.value = true;
};

const openEditCourseModal = (course: any) => {
  isEditMode.value = true;
  Object.assign(courseForm, {
    ...course,
    category_id: course.categoryId || course.category_id || null,
    completion_condition: course.completionCondition || course.completion_condition || 90,
  });
  showCourseModal.value = true;
};

const closeCourseModal = () => { showCourseModal.value = false; };

const handleSaveCourse = async () => {
  const trimmedTitle = courseForm.title.trim();
  const trimmedDesc = courseForm.description ? courseForm.description.trim() : '';
  
  courseForm.title = trimmedTitle;
  courseForm.description = trimmedDesc;

  const isDuplicate = store.courses.some((c: any) => 
    c.title.trim().toLowerCase() === trimmedTitle.toLowerCase() && 
    c.id !== courseForm.id 
  );

  if (isDuplicate) {
    ElMessage.warning('Tên khóa học này đã tồn tại! Vui lòng chọn một tên khác.');
    return;
  }
  const coursePayload = {
    ...courseForm,
    categoryId: courseForm.category_id,
    completionCondition: courseForm.completion_condition,
  };
  if (isEditMode.value) {
    try {
      await ElMessageBox.confirm("Xác nhận cập nhật?", "Cảnh báo", { confirmButtonText: "Lưu", cancelButtonText: "Hủy", type: "warning" });
      const success = await store.updateCourse(courseForm.id, coursePayload);
      if (success) closeCourseModal();
    } catch (e) {}
  } else {
    const success = await store.createCourse(coursePayload);
    if (success) closeCourseModal();
  }
};

const handlePublishCourse = async (courseId: number) => {
  try {
    await store.fetchLessons(courseId);
    
    if (!store.currentLessons || store.currentLessons.length === 0) {
      ElMessage.error("Khóa học rỗng! Bạn phải thêm ít nhất 1 Bài giảng trước khi phát hành.");
      return;
    }

    await ElMessageBox.confirm("Xác nhận mở chạy khóa học này?", "Xác nhận", { type: "success", confirmButtonText: "Mở chạy", cancelButtonText: "Hủy" });
    
    const success = await store.updateCourseStatus(courseId, 'PUBLISHED');
    if (success) {
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error("Lỗi khi mở chạy khóa học.");
  }
};

const handleHideCourse = async (courseId: number) => {
  try {
    await ElMessageBox.confirm(
      "Bạn có chắc chắn muốn Ẩn khóa học này?",
      "Cảnh báo Ẩn Khóa học",
      { type: "warning", confirmButtonText: "Vẫn ẩn", cancelButtonText: "Hủy" }
    );

    await store.updateCourseStatus(courseId, 'HIDDEN');
    
  } catch (error: any) {
    if (error === 'cancel') return;
    if (error?.response?.status === 409 || error?.response?.data?.code === 409) {
      ElMessageBox.alert(
        "Không thể Ẩn khóa học này vì nó ĐANG NẰM TRONG LỘ TRÌNH hoặc ĐANG CÓ NGƯỜI HỌC. Vui lòng gỡ khỏi lộ trình trước!",
        "Ràng buộc dữ liệu",
        { type: "error" }
      );
    } else {
      ElMessage.error("Có lỗi xảy ra khi cập nhật trạng thái.");
    }
  }
};

const openLessonManager = async (course: any) => {
  selectedCourse.value = course;
  showLessonDrawer.value = true;
  cancelEditLesson();
  await store.fetchLessons(course.id);
};

const cancelEditLesson = () => {
  isEditLessonMode.value = false;
  editingLessonId.value = null;
  Object.assign(lessonForm, { title: "", content_type: "VIDEO", video_url: "", content: "", attachment_url: "" });
};

const openEditLesson = (lesson: any) => {
  isEditLessonMode.value = true;
  editingLessonId.value = lesson.id;
  Object.assign(lessonForm, {
    title: lesson.title,
    content_type: lesson.content_type || "VIDEO",
    video_url: lesson.video_url || "",
    content: lesson.content || "",
    attachment_url: lesson.attachmentUrl || lesson.attachment_url || "",
  });
};

const handleDeleteLesson = async (lesson: any) => {
  try {
    await ElMessageBox.confirm("Xóa bài giảng?", "Cảnh báo", { type: "error" });
    await store.deleteLesson(lesson.id, selectedCourse.value.id);
    if (editingLessonId.value === lesson.id) cancelEditLesson();
  } catch (e) {}
};

const handleSaveLesson = async () => {
  if (!lessonForm.title) return ElMessage.warning("Nhập tiêu đề!");
  if (lessonForm.content_type === "VIDEO" && !lessonForm.video_url) return ElMessage.warning("Nhập Link Video!");
  if (lessonForm.content_type === "PDF" && !lessonForm.attachment_url) return ElMessage.warning("Vui lòng tải file PDF hoặc dán link!");
  if (lessonForm.content_type === "ARTICLE" && !lessonForm.content) return ElMessage.warning("Nhập nội dung bài đọc!");

  let finalVideoUrl = "";
  if (lessonForm.content_type === "VIDEO") {
    finalVideoUrl = lessonForm.video_url;
  } else if (lessonForm.content_type === "PDF") {
    finalVideoUrl = lessonForm.attachment_url;
  }

  const payloadToSave = {
    course_id: selectedCourse.value.id,
    title: lessonForm.title,
    content_type: lessonForm.content_type,
    video_url: finalVideoUrl,
    content: lessonForm.content,
    attachmentUrl: lessonForm.attachment_url,
  };

  if (isEditLessonMode.value && editingLessonId.value) {
    try {
      await ElMessageBox.confirm("Xác nhận sửa?", "Cảnh báo", { type: "warning" });
      const success = await store.updateLesson(editingLessonId.value, payloadToSave);
      if (success) {
        ElMessage.success("Cập nhật thành công!");
        await store.fetchLessons(selectedCourse.value.id);
        cancelEditLesson();
      }
    } catch (e) {}
  } else {
    const success = await store.createLesson(payloadToSave);
    if (success) {
      ElMessage.success("Thêm bài giảng thành công!");
      await store.fetchLessons(selectedCourse.value.id);
      cancelEditLesson();
    }
  }
};

const handleDocxUpload = (uploadFile: any) => {
  const file = uploadFile.raw;
  if (!file) return;
  const loading = ElLoading.service({ text: "Đang trích xuất văn bản từ file Word..." });
  const reader = new FileReader();
  reader.onload = async (e: any) => {
    try {
      const arrayBuffer = e.target.result;
      const result = await mammoth.extractRawText({ arrayBuffer });
      lessonForm.content = result.value;
      ElMessage.success("Đã trích xuất giáo trình thành công!");
    } catch (error) {
      ElMessage.error("Lỗi khi đọc file Word!");
    } finally {
      loading.close();
    }
  };
  reader.readAsArrayBuffer(file);
};

const handlePdfUpload = async (uploadFile: any) => {
  const file = uploadFile.raw;
  if (!file) return;
  const loading = ElLoading.service({ text: "Đang tải PDF lên máy chủ đám mây..." });
  try {
    const formData = new FormData();
    formData.append("file", file);
    formData.append("folder", "lms_course_documents");
    const res: any = await request.post("/files/upload", formData, { headers: { "Content-Type": "multipart/form-data" } });
    const uploadedUrl = res.message || res.result || res.data?.message;
    if (uploadedUrl && typeof uploadedUrl === "string" && uploadedUrl.startsWith("http")) {
      lessonForm.attachment_url = uploadedUrl;
      ElMessage.success("Tải lên PDF thành công!");
    } else {
      ElMessage.error("Không nhận được Link URL từ Server!");
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || "Đã xảy ra lỗi khi tải lên PDF!");
  } finally {
    loading.close();
  }
};

// ==========================================
// --- XỬ LÝ BÀI THI ---
// ==========================================
const openQuizManager = async (course: any) => {
  selectedCourse.value = course;
  showQuizDrawer.value = true;
  activeQuizTab.value = "fixed";

  await store.fetchQuiz(course.id);
  handleSearchBank();

  if (store.currentQuiz) {
    quizForm.time_limit_minutes = store.currentQuiz.timeLimitMinutes || store.currentQuiz.time_limit_minutes || 15;
    quizForm.pass_score = store.currentQuiz.passScore || store.currentQuiz.pass_score || 80;
    quizForm.total_questions = store.currentQuiz.totalQuestions || store.currentQuiz.total_questions || 10;
    quizForm.target_essay_count = store.currentQuiz.targetEssayCount || store.currentQuiz.target_essay_count || 0;
    
    const targetLevels = store.currentQuiz.targetLevels || store.currentQuiz.target_levels;
    quizForm.target_levels = targetLevels ? (typeof targetLevels === "string" ? targetLevels.split(",") : targetLevels) : [];
    
    const targetQTypes = store.currentQuiz.targetQuestionTypes || store.currentQuiz.target_question_types;
    quizForm.target_question_types = targetQTypes ? (typeof targetQTypes === "string" ? targetQTypes.split(",") : targetQTypes) : [];
    
    if (store.currentQuiz.questions && store.currentQuiz.questions.length > 0) {
      quizForm.questions = store.currentQuiz.questions.map((q: any) => {
        const type = q.questionType || q.question_type || "SINGLE_CHOICE";
        const correctIndex = q.options ? q.options.findIndex((o: any) => o.isCorrect || o.is_correct) : 0;
        return {
          ...q,
          question_type: type,
          gradingMode: q.gradingMode || q.grading_mode || "AUTO_PASS",
          explanation: q.explanation || "",
          correctIndex: correctIndex !== -1 ? correctIndex : 0,
          fromBank: q.isFromBank || q.is_from_bank || false,
          options: q.options ? q.options.map((o: any) => ({ ...o, is_correct: o.isCorrect || o.is_correct })) : [],
        };
      });
    } else {
      Object.assign(quizForm, { time_limit_minutes: 15, pass_score: 80, total_questions: 10, target_essay_count: 0, target_levels: [], target_question_types: [], questions: [] });
    }
  } else {
    Object.assign(quizForm, { time_limit_minutes: 15, pass_score: 80, total_questions: 10, target_essay_count: 0, target_levels: [], target_question_types: [], questions: [] });
  }
};

const handleSearchBank = async () => {
  const courseCatId = selectedCourse.value?.categoryId || selectedCourse.value?.category_id || -1;
  store.fetchBankQuestions(bankSearch.keyword, bankSearch.level, courseCatId, bankSearch.questionType);
  
  //  GỌI API ĐẾM SỐ LƯỢNG CÂU HỎI TRONG KHO ĐỂ HIỆN CẢNH BÁO
  if (store.fetchBankQuestionCount) {
    await store.fetchBankQuestionCount(courseCatId);
  }
};

const isNotEnoughQuestions = computed(() => {
  const neededRandomCount = Math.max(0, quizForm.total_questions - quizForm.questions.length);
  // Sử dụng biến totalBankQuestionsCount từ store, mặc định là 0 nếu chưa tải xong
  const bankTotal = store.totalBankQuestionsCount || 0;
  return neededRandomCount > bankTotal;
});

const getCategoryNameById = (id: number | null) => {
  if (id === null || id === undefined) return "Chưa phân loại";
  const cat = categories.value.find((c) => c.id === id);
  return cat ? cat.name : "Chưa phân loại";
};

const isQuestionAlreadyPinned = (content: string) => {
  return quizForm.questions.some((q) => q.content === content);
};

const pickQuestionFromBank = (bankQuestion: any) => {
  if (quizForm.questions.length >= quizForm.total_questions) {
    ElMessage.warning("Số lượng câu hỏi ghim đã đạt giới hạn!");
    return;
  }
  const type = bankQuestion.questionType || bankQuestion.question_type || "SINGLE_CHOICE";
  const correctIndex = bankQuestion.options ? bankQuestion.options.findIndex((o: any) => o.isCorrect || o.is_correct) : 0;
  
  quizForm.questions.push({
    content: bankQuestion.content,
    question_type: type,
    gradingMode: bankQuestion.gradingMode || bankQuestion.grading_mode || "AUTO_PASS",
    explanation: bankQuestion.explanation || "",
    correctIndex: correctIndex !== -1 ? correctIndex : 0,
    fromBank: true,
    options: bankQuestion.options ? bankQuestion.options.map((o: any) => ({ content: o.content, is_correct: o.isCorrect || o.is_correct })) : [],
  });
  ElMessage.success("Đã ghim câu hỏi vào bài thi!");
};

const addQuestion = () => {
  quizForm.questions.push({
    content: "",
    question_type: "SINGLE_CHOICE",
    correctIndex: 0,
    fromBank: false,
    gradingMode: "AUTO_PASS",
    explanation: "",
    options: [{ content: "", is_correct: true }, { content: "", is_correct: false }],
  });
};

const removeQuestion = (qIndex: number) => { quizForm.questions.splice(qIndex, 1); };
const addOption = (qIndex: number) => { 
  if (quizForm.questions[qIndex].options.length >= 4) {
    ElMessage.warning("Một câu hỏi trắc nghiệm chỉ được có tối đa 4 đáp án!");
    return;
  }
  quizForm.questions[qIndex].options.push({ content: "", is_correct: false }); 
};
const removeOption = (qIndex: number, oIndex: number) => { quizForm.questions[qIndex].options.splice(oIndex, 1); };

const handleTypeChange = (qIndex: number) => {
  const q = quizForm.questions[qIndex];
  if (q.question_type === "SINGLE_CHOICE") {
    const firstCorrect = q.options.findIndex((o: any) => o.is_correct);
    q.correctIndex = firstCorrect !== -1 ? firstCorrect : 0;
    markCorrectOption(qIndex, q.correctIndex);
  }
};

const markCorrectOption = (qIndex: number, oIndex: number) => {
  if (quizForm.questions[qIndex].question_type === "SINGLE_CHOICE") {
    quizForm.questions[qIndex].options.forEach((opt: any, idx: number) => { opt.is_correct = idx === oIndex; });
  }
};

const handleSaveQuiz = async () => {
  if (quizForm.questions.length > quizForm.total_questions) {
    ElMessage.warning(`Lỗi: Đã ghim ${quizForm.questions.length} câu, nhưng Tổng số chỉ là ${quizForm.total_questions}!`);
    return;
  }
  
if (isNotEnoughQuestions.value) { 
    ElMessage.error("Không đủ câu hỏi trong ngân hàng để bốc ngẫu nhiên!");
    return; 
  }

  // 🌟 1. CHECK TRÙNG LẶP NỘI DUNG GIỮA CÁC CÂU HỎI
  const questionContents = quizForm.questions.map((q: any) => q.content ? q.content.trim().toLowerCase() : "");
  const uniqueQuestions = new Set(questionContents);
  if (uniqueQuestions.size !== questionContents.length) {
    ElMessage.warning("Có câu hỏi bị trùng lặp nội dung trong danh sách! Vui lòng kiểm tra lại.");
    return;
  }

  for (const q of quizForm.questions) {
    const contentTrimmed = q.content ? q.content.trim() : "";
    if (!contentTrimmed) {
      ElMessage.warning("Vui lòng điền đầy đủ nội dung câu hỏi ghim!");
      return;
    }

    // 🌟 2. KIỂM TRA ĐỘ DÀI CÂU HỎI (CHUNG CHO MỌI LOẠI)
    if (contentTrimmed.length < 5 || contentTrimmed.length > 500) {
      ElMessage.warning("Nội dung câu hỏi phải từ 5 đến 500 ký tự!");
      return;
    }

    // ====================================================
    // 🌟 VALIDATE DÀNH CHO CÂU TỰ LUẬN (ESSAY)
    // ====================================================
    if (q.question_type === "ESSAY" || (q as any).questionType === "ESSAY") {
      const explanationTrimmed = q.explanation ? q.explanation.trim() : "";
      
      // Chấm Tự Động (AUTO_PASS) -> Bắt buộc có Đáp án mẫu
      if ((q.gradingMode === "AUTO_PASS" || (q as any).grading_mode === "AUTO_PASS") && !explanationTrimmed) {
        ElMessage.warning("Chế độ Chấm Tự Động: BẮT BUỘC phải điền Đáp án mẫu / Tiêu chí!");
        return;
      }

      // Check độ dài Đáp án mẫu (Nếu có điền)
      if (explanationTrimmed && (explanationTrimmed.length < 5 || explanationTrimmed.length > 500)) {
        ElMessage.warning("Đáp án mẫu / Tiêu chí phải từ 5 đến 500 ký tự!");
        return;
      }
    } 
    else {
      if (q.options.length < 2) {
        ElMessage.warning("Câu hỏi trắc nghiệm phải có ít nhất 2 đáp án!");
        return;
      }

      if (q.options.some((o: any) => !o.content || !o.content.trim())) {
        ElMessage.warning("Vui lòng điền đầy đủ nội dung các đáp án trắc nghiệm!");
        return;
      }

      // 🌟 CHECK TRÙNG LẶP ĐÁP ÁN TRONG CÙNG 1 CÂU HỎI
      const optionContents = q.options.map((o: any) => o.content.trim().toLowerCase());
      const uniqueOptions = new Set(optionContents);
      if (uniqueOptions.size !== optionContents.length) {
        ElMessage.warning(`Các đáp án trong câu hỏi "${contentTrimmed.substring(0, 20)}..." đang bị trùng lặp nội dung!`);
        return;
      }

      // 🌟 CHECK ĐIỀU KIỆN SỐ LƯỢNG ĐÁP ÁN ĐÚNG
      const correctCount = q.options.filter((o: any) => o.is_correct || o.isCorrect).length;

      // Loại 1 Đáp án -> Bắt buộc có CHÍNH XÁC 1 đáp án đúng
      if (q.question_type === "SINGLE_CHOICE" && correctCount !== 1) {
        ElMessage.warning(`Câu hỏi "${contentTrimmed.substring(0, 20)}...": Loại "1 Đáp án" bắt buộc phải chọn 1 đáp án đúng!`);
        return;
      }

      // Loại Nhiều Đáp án -> Bắt buộc có TỪ 2 ĐÁP ÁN ĐÚNG TRỞ LÊN
      if (q.question_type === "MULTIPLE_CHOICE" && correctCount < 1) {
        ElMessage.warning(`Câu hỏi "${contentTrimmed.substring(0, 20)}...": Loại "Nhiều đáp án" phải có ít nhất 1 đáp án đúng!`);
        return;
      }
    }
  }

  const payload = {
    time_limit_minutes: quizForm.time_limit_minutes,
    timeLimitMinutes: quizForm.time_limit_minutes,
    pass_score: quizForm.pass_score,
    passScore: quizForm.pass_score,
    total_questions: quizForm.total_questions,
    totalQuestions: quizForm.total_questions,
    target_essay_count: quizForm.target_essay_count,
    targetEssayCount: quizForm.target_essay_count,
    target_levels: quizForm.target_levels,
    targetLevels: quizForm.target_levels,
    target_question_types: quizForm.target_question_types,
    targetQuestionTypes: quizForm.target_question_types,
    questions: quizForm.questions.map((q: any) => ({
      content: q.content,
      question_type: q.question_type,
      questionType: q.question_type,
      gradingMode: q.gradingMode,
      grading_mode: q.gradingMode,
      explanation: q.explanation,
      is_from_bank: q.fromBank,
      isFromBank: q.fromBank,
      options: q.question_type === "ESSAY" ? [] : q.options.map((o: any) => ({ content: o.content, is_correct: o.is_correct, isCorrect: o.is_correct })),
    })),
  };

  const success = await store.saveQuizConfig(selectedCourse.value.id, payload);
  if (success) {
    showQuizDrawer.value = false;
  }
};

const openCertificateManager = (course: any) => {
  router.push({ name: "CourseCertificateConfig", params: { courseId: course.id } });
};
</script>
<style scoped>
.lms-course-page {
  color: #0f172a;
}
.lms-field-label {
  margin-bottom: 8px;
  display: block;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #64748b;
}
.lms-course-page :deep(.el-input__wrapper),
.lms-course-page :deep(.el-select__wrapper),
.lms-course-page :deep(.el-input-number .el-input__wrapper),
.lms-course-page :deep(.el-textarea__inner),
.custom-dialog :deep(.el-input__wrapper),
.custom-dialog :deep(.el-select__wrapper),
.custom-quiz-dialog :deep(.el-input__wrapper),
.custom-quiz-dialog :deep(.el-select__wrapper) {
  min-height: 44px;
  border-radius: 14px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
}
.lms-course-page :deep(.el-input__wrapper:hover),
.lms-course-page :deep(.el-select__wrapper:hover),
.lms-course-page :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #a5b4fc inset;
}
.lms-course-page :deep(.el-table__inner-wrapper::before) {
  display: none;
}
.lms-course-page :deep(.el-table__header th) {
  background: #f8fafc !important;
  color: #64748b;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}
.lms-course-page :deep(.el-table__row:hover > td) {
  background: #f8fafc !important;
}
.custom-dialog :deep(.el-dialog),
.custom-quiz-dialog :deep(.el-dialog) {
  overflow: hidden;
  border-radius: 28px;
}
.custom-dialog :deep(.el-dialog__header),
.custom-quiz-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding: 22px 28px;
  border-bottom: 1px solid #e2e8f0;
  background: linear-gradient(135deg, #ffffff 0%, #eef2ff 100%);
}
.custom-dialog :deep(.el-dialog__title),
.custom-quiz-dialog :deep(.el-dialog__title) {
  font-weight: 900;
  color: #0f172a;
}
.lesson-drawer :deep(.el-drawer__header),
.path-drawer :deep(.el-drawer__header) {
  margin-bottom: 0;
  padding: 22px 24px;
  border-bottom: 1px solid #e2e8f0;
  font-weight: 900;
  color: #0f172a;
}
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  border-radius: 999px;
  background: #cbd5e1;
}
.custom-quiz-tabs :deep(.el-tabs__content) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.custom-quiz-tabs :deep(.el-tab-pane) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  height: 100%;
}
</style>
