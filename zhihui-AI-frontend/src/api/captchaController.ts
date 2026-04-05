import request from '@/request';

export async function generateCaptcha(operationType: string) {
  return request<API.BaseResponseString_>('/api/captcha/generate', {
    method: 'POST',
    data: { operationType },
  });
}

export async function verifyCaptcha(captcha: string, operationType: string) {
  return request<API.BaseResponseBoolean_>('/api/captcha/verify', {
    method: 'POST',
    data: { captcha, operationType },
  });
}
