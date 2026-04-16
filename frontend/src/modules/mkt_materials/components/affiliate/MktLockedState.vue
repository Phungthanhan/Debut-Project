<template>
  <div class="relative w-full h-[600px] rounded-3xl overflow-hidden border border-gray-100 flex items-center justify-center bg-gray-50">
    <div class="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')] opacity-10"></div>
    <div class="absolute inset-0 bg-gradient-to-t from-white via-white/80 to-transparent backdrop-blur-[6px]"></div>
    
    <div class="relative z-10 max-w-md text-center px-6">
      <div class="w-24 h-24 bg-red-50 text-red-500 rounded-full flex items-center justify-center mx-auto mb-6 shadow-sm border-8 border-white">
        <svg class="w-10 h-10" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"></path></svg>
      </div>
      <h2 class="text-2xl font-black text-gray-900 mb-3">Kho Vũ Khí Đã Bị Khóa</h2>
      <p class="text-gray-500 mb-8 leading-relaxed">
        Để bảo vệ thương hiệu và đảm bảo bạn có kỹ năng tốt nhất, bạn cần hoàn thành <span class="font-bold text-gray-900">Khóa đào tạo Tân Binh</span> trước khi lấy tài nguyên đi bán hàng.
      </p>
      
      <router-link to="/portal/affiliate/courses">
        <el-button type="primary" size="large" class="w-full font-bold rounded-xl h-12 shadow-lg shadow-indigo-200">
          TỚI KHÓA HỌC NGAY
        </el-button>
      </router-link>
    </div>
  </div>
</template>