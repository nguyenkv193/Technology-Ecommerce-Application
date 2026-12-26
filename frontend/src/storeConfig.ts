const runtime = (globalThis as typeof globalThis & {
  techStoreConfig?: Record<string, string>
}).techStoreConfig

export const storeConfig = {
  google: runtime?.VITE_GOOGLE_OAUTH_ENABLED ?? import.meta.env.VITE_GOOGLE_OAUTH_ENABLED,
  crisp: runtime?.VITE_CRISP_WEBSITE_ID ?? import.meta.env.VITE_CRISP_WEBSITE_ID,
  bankId: runtime?.VITE_VIETQR_BANK_ID ?? import.meta.env.VITE_VIETQR_BANK_ID,
  bankName: runtime?.VITE_VIETQR_BANK_NAME ?? import.meta.env.VITE_VIETQR_BANK_NAME,
  accountNo: runtime?.VITE_VIETQR_ACCOUNT_NO ?? import.meta.env.VITE_VIETQR_ACCOUNT_NO,
  accountName: runtime?.VITE_VIETQR_ACCOUNT_NAME ?? import.meta.env.VITE_VIETQR_ACCOUNT_NAME,
}
