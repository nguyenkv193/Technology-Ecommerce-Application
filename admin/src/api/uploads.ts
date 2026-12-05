import apiClient from './client'

export type UploadFolder = 'banners' | 'products' | 'brands' | 'techstore'

export async function uploadAdminImage(file: File, folder: UploadFolder = 'techstore'): Promise<string> {
  const formData = new FormData()
  formData.append('file', file)
  const response = await apiClient.post<{ success: boolean; data: { url: string; publicId: string }; message?: string }>(
    '/uploads/image',
    formData,
    {
      params: { folder },
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 30000
    }
  )
  const url = response.data?.data?.url
  if (!url) {
    throw new Error(response.data?.message || 'Không nhận được URL ảnh từ máy chủ')
  }
  return url
}
