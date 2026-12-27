<template>
  <div class="min-h-[60vh] flex flex-col items-center justify-center text-center px-4 py-10 sm:py-14">
    <img
      src="/images/not-found-404.jpg"
      alt="Không tìm thấy trang"
      class="w-full max-w-[420px] sm:max-w-[500px] h-auto object-contain select-none mix-blend-multiply mb-4"
    />

    <h1 class="text-xl sm:text-[26px] font-bold text-zinc-900 tracking-tight leading-snug">
      Đường dẫn đã hết hạn truy cập hoặc không tồn tại
    </h1>

    <p class="mt-2 text-sm sm:text-[15px] text-zinc-600">
      Quý khách có thể liên hệ tổng đài miễn phí
      <a href="tel:18008889" class="font-semibold text-[#dc2626] hover:underline">1800 8889</a>
      để được hỗ trợ
    </p>

    <router-link
      to="/"
      class="mt-6 inline-flex items-center justify-center px-8 py-3 rounded-full bg-[#dc2626] hover:bg-[#b91c1c] text-white text-sm sm:text-[15px] font-semibold shadow-sm shadow-red-600/20 transition-colors"
    >
      Về trang chủ
    </router-link>
  </div>
</template>
