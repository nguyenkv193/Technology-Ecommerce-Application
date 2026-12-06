<template>
  <footer class="bg-[#141010] text-zinc-400 mt-16 border-t border-amber-500/20">
    <!-- Festive Tết Top Accent Strip -->
    <div class="h-1 w-full bg-gradient-to-r from-[#8e1717] via-amber-400 to-[#8e1717]"></div>

    <!-- 1. Top Bar: Store & Hotlines -->
    <div class="border-b border-white/10 bg-white/[0.02]">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
        <div class="flex flex-col lg:flex-row items-start lg:items-center justify-between gap-4 text-xs">
          <div class="flex items-center gap-3">
            <div class="w-9 h-9 rounded-xl bg-gradient-to-br from-[#991b1b] to-[#7f1d1d] text-amber-200 flex items-center justify-center shrink-0 border border-amber-400/30 shadow-xs">
              <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z" />
                <circle cx="12" cy="10" r="3" />
              </svg>
            </div>
            <div>
              <div class="font-bold text-white text-xs sm:text-sm flex flex-wrap items-center gap-2">
                <span>Hệ thống TechStore chính hãng</span>
                <span class="inline-flex items-center px-2 py-0.5 rounded-md text-[10px] font-semibold bg-amber-500/15 text-amber-300 border border-amber-400/30">
                  Ưu đãi Tết 2027
                </span>
              </div>
              <p class="text-[11px] text-zinc-400 mt-0.5">Giao hàng toàn quốc • Bảo hành chính hãng 12–24 tháng</p>
            </div>
          </div>

          <div class="flex flex-wrap items-center gap-4 sm:gap-6 text-[11px]">
            <a href="tel:19008888" class="flex items-center gap-2.5 group">
              <span class="w-8 h-8 rounded-lg bg-emerald-500/10 text-emerald-400 flex items-center justify-center shrink-0 border border-emerald-500/20 group-hover:bg-emerald-500/20 transition-colors">
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/></svg>
              </span>
              <div>
                <span class="text-zinc-400 block text-[10px]">Tư vấn mua hàng</span>
                <span class="font-bold text-white group-hover:text-amber-300 transition-colors">1900 8888 <span class="font-normal text-zinc-500 text-[10px]">(Nhánh 1)</span></span>
              </div>
            </a>

            <div class="h-6 w-px bg-white/10 hidden sm:block"></div>

            <a href="tel:19008888" class="flex items-center gap-2.5 group">
              <span class="w-8 h-8 rounded-lg bg-sky-500/10 text-sky-400 flex items-center justify-center shrink-0 border border-sky-500/20 group-hover:bg-sky-500/20 transition-colors">
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/></svg>
              </span>
              <div>
                <span class="text-zinc-400 block text-[10px]">Hỗ trợ kỹ thuật</span>
                <span class="font-bold text-white group-hover:text-amber-300 transition-colors">1900 8888 <span class="font-normal text-zinc-500 text-[10px]">(Nhánh 2)</span></span>
              </div>
            </a>

            <div class="h-6 w-px bg-white/10 hidden sm:block"></div>

            <a href="tel:18008889" class="flex items-center gap-2.5 group">
              <span class="w-8 h-8 rounded-lg bg-amber-500/10 text-amber-400 flex items-center justify-center shrink-0 border border-amber-500/20 group-hover:bg-amber-500/20 transition-colors">
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              </span>
              <div>
                <span class="text-zinc-400 block text-[10px]">Góp ý, khiếu nại</span>
                <span class="font-bold text-white group-hover:text-amber-300 transition-colors">1800 8889 <span class="font-normal text-zinc-500 text-[10px]">(Miễn phí)</span></span>
              </div>
            </a>
          </div>
        </div>
      </div>
    </div>

    <!-- 2. Main Footer Content -->
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-12 gap-8">
        <!-- Brand & Contact -->
        <div class="lg:col-span-4 space-y-4">
          <div class="inline-flex items-center bg-white px-2.5 py-1.5 rounded-xl shadow-xs">
            <img src="/logo.png" alt="TechStore Logo" class="h-7 w-auto object-contain" />
          </div>
          <p class="text-xs leading-relaxed text-zinc-400 max-w-sm">
            Hệ sinh thái bán lẻ công nghệ chính hãng: Flagship Smartphone, Laptop, Tablet, Phụ kiện & Thiết bị thông minh.
          </p>

          <div class="space-y-1.5 text-[11px] max-w-xs">
            <div class="flex items-center justify-between py-1 border-b border-white/10">
              <span class="text-zinc-400">Giờ làm việc:</span>
              <span class="font-medium text-zinc-200">08:00 - 21:30 (Hàng ngày)</span>
            </div>
            <div class="flex items-center justify-between py-1 border-b border-white/10">
              <span class="text-zinc-400">Email hỗ trợ:</span>
              <a href="mailto:support@techstore.vn" class="font-medium text-amber-300 hover:underline">support@techstore.vn</a>
            </div>
          </div>

          <div class="flex items-center gap-2 pt-1">
            <a href="#" aria-label="Facebook" class="w-8 h-8 rounded-lg bg-white/5 border border-white/10 hover:bg-[#1877F2] hover:border-[#1877F2] text-zinc-300 hover:text-white flex items-center justify-center transition-colors">
              <svg class="w-4 h-4 fill-current" viewBox="0 0 24 24"><path d="M24 12.073c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.47h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.47h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z"/></svg>
            </a>
            <a href="#" aria-label="YouTube" class="w-8 h-8 rounded-lg bg-white/5 border border-white/10 hover:bg-[#FF0000] hover:border-[#FF0000] text-zinc-300 hover:text-white flex items-center justify-center transition-colors">
              <svg class="w-4 h-4 fill-current" viewBox="0 0 24 24"><path d="M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505A3.017 3.017 0 0 0 .502 6.186C0 8.07 0 12 0 12s0 3.93.502 5.814a3.016 3.016 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.93 24 12 24 12s0-3.93-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z"/></svg>
            </a>
            <a href="#" aria-label="TikTok" class="w-8 h-8 rounded-lg bg-white/5 border border-white/10 hover:bg-zinc-800 text-zinc-300 hover:text-white flex items-center justify-center transition-colors">
              <svg class="w-4 h-4 fill-current" viewBox="0 0 24 24"><path d="M12.525.02c1.31-.02 2.61-.01 3.91-.02.08 1.53.63 3.09 1.75 4.17 1.12 1.11 2.7 1.62 4.24 1.79v4.03c-1.44-.05-2.89-.35-4.2-.97-.57-.26-1.1-.59-1.62-.97v7.55a6.52 6.52 0 0 1-1.33 3.97 6.568 6.568 0 0 1-4.75 2.58 6.536 6.536 0 0 1-5.18-1.92 6.516 6.516 0 0 1-1.89-4.87c.07-3.58 2.97-6.52 6.55-6.57.48-.01.96.04 1.43.14v4.06c-.44-.14-.9-.2-1.36-.18-1.42.06-2.65 1.13-2.81 2.55a2.536 2.536 0 0 0 2.14 2.79c1.38.2 2.74-.75 2.89-2.14.03-.43.03-.86.03-1.29V.02h.15z"/></svg>
            </a>
            <a href="#" aria-label="Zalo" class="w-8 h-8 rounded-lg bg-white/5 border border-white/10 hover:bg-[#0068FF] hover:border-[#0068FF] text-zinc-300 hover:text-white flex items-center justify-center transition-colors font-bold text-[11px]">
              Zalo
            </a>
          </div>
        </div>

        <!-- Quick Links -->
        <div class="lg:col-span-2">
          <h4 class="text-xs font-bold uppercase tracking-wider text-amber-200/90 mb-3.5">Điều hướng</h4>
          <ul class="space-y-2.5 text-xs">
            <li><router-link to="/products" class="hover:text-white transition-colors">Tất cả sản phẩm</router-link></li>
            <li><router-link to="/cart" class="hover:text-white transition-colors">Giỏ hàng & Thanh toán</router-link></li>
            <li><router-link to="/orders" class="hover:text-white transition-colors">Tra cứu đơn hàng</router-link></li>
            <li><router-link to="/wishlist" class="hover:text-white transition-colors">Danh sách yêu thích</router-link></li>
            <li><router-link to="/profile" class="hover:text-white transition-colors">Tài khoản & Địa chỉ</router-link></li>
          </ul>
        </div>

        <!-- Policies -->
        <div class="lg:col-span-3">
          <h4 class="text-xs font-bold uppercase tracking-wider text-amber-200/90 mb-3.5">Chính sách & Cam kết</h4>
          <ul class="space-y-2.5 text-xs text-zinc-400">
            <li class="flex items-center gap-2">
              <span class="w-1.5 h-1.5 rounded-full bg-amber-400 shrink-0"></span>
              <span>Bảo hành chính hãng toàn quốc</span>
            </li>
            <li class="flex items-center gap-2">
              <span class="w-1.5 h-1.5 rounded-full bg-amber-400 shrink-0"></span>
              <span>Đổi trả 1-đổi-1 trong 30 ngày</span>
            </li>
            <li class="flex items-center gap-2">
              <span class="w-1.5 h-1.5 rounded-full bg-amber-400 shrink-0"></span>
              <span>Giao hỏa tốc nội thành 2 giờ</span>
            </li>
            <li class="flex items-center gap-2">
              <span class="w-1.5 h-1.5 rounded-full bg-amber-400 shrink-0"></span>
              <span>Kiểm tra hàng trước khi thanh toán</span>
            </li>
            <li class="flex items-center gap-2">
              <span class="w-1.5 h-1.5 rounded-full bg-amber-400 shrink-0"></span>
              <span>Bảo mật thông tin khách hàng</span>
            </li>
          </ul>
        </div>

        <!-- Payments & Trust -->
        <div class="lg:col-span-3 space-y-5">
          <div>
            <h4 class="text-xs font-bold uppercase tracking-wider text-amber-200/90 mb-3">Phương thức thanh toán</h4>
            <div class="grid grid-cols-2 gap-2">
              <div class="flex items-center gap-2 px-2.5 py-1.5 rounded-xl bg-white/5 border border-white/10">
                <PaymentMethodLogo method="COD" size="sm" />
                <span class="text-[11px] font-medium text-zinc-200">COD Tiền mặt</span>
              </div>
              <div class="flex items-center gap-2 px-2.5 py-1.5 rounded-xl bg-white/5 border border-white/10">
                <PaymentMethodLogo method="BANK_TRANSFER" size="sm" />
                <span class="text-[11px] font-medium text-zinc-200">VietQR</span>
              </div>
              <div class="flex items-center gap-2 px-2.5 py-1.5 rounded-xl bg-white/5 border border-white/10">
                <PaymentMethodLogo method="VNPAY" size="sm" />
                <span class="text-[11px] font-medium text-zinc-200">VNPay</span>
              </div>
              <div class="flex items-center gap-2 px-2.5 py-1.5 rounded-xl bg-white/5 border border-white/10">
                <PaymentMethodLogo method="MOMO" size="sm" />
                <span class="text-[11px] font-medium text-zinc-200">Ví MoMo</span>
              </div>
            </div>
          </div>

          <div>
            <h4 class="text-xs font-bold uppercase tracking-wider text-amber-200/90 mb-2.5">Chứng nhận uy tín</h4>
            <div class="flex flex-wrap items-center gap-2">
              <div class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-blue-950/60 border border-blue-800/60 text-[10px] font-bold text-blue-300">
                <svg class="w-3.5 h-3.5 text-red-500 fill-current" viewBox="0 0 24 24">
                  <path d="M12 2L4 5v6.09c0 5.05 3.41 9.76 8 10.91 4.59-1.15 8-5.86 8-10.91V5l-8-3zm0 4.5c1.38 0 2.5 1.12 2.5 2.5S13.38 11.5 12 11.5 9.5 10.38 9.5 9s1.12-2.5 2.5-2.5zM7 16c0-2.21 2.24-4 5-4s5 1.79 5 4H7z"/>
                </svg>
                <span>ĐÃ THÔNG BÁO BCT</span>
              </div>
              <div class="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-white/5 border border-white/10 text-[10px] font-bold text-zinc-300">
                <svg class="w-3 h-3 text-emerald-400" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><rect width="18" height="11" x="3" y="11" rx="2" ry="2"/><path d="m7 11V7a5 5 0 0 1 10 0v4"/></svg>
                <span>SSL SECURED</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 3. Bottom Bar -->
      <div class="mt-10 pt-6 border-t border-white/10 flex flex-col md:flex-row items-start md:items-center justify-between gap-3 text-[11px] text-zinc-500">
        <div>
          © 2026 <span class="text-zinc-300 font-medium">TechStore System</span>. All rights reserved.
        </div>
        <div class="flex flex-wrap items-center gap-3">
          <span>Công Ty Cổ Phần Công Nghệ TechStore</span>
          <span class="hidden sm:inline">•</span>
          <span>TP. Thủ Đức, TP. Hồ Chí Minh</span>
          <span class="hidden sm:inline">•</span>
          <span>Hotline: (028) 7300 8888</span>
        </div>
      </div>
    </div>
  </footer>
</template>

<script setup lang="ts">
import PaymentMethodLogo from '@/components/common/PaymentMethodLogo.vue'
</script>
