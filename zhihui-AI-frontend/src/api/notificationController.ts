import request from '@/request';

export async function getNotificationList(data: API.NotificationQueryRequest) {
  return request<API.BaseResponsePageNotification_>('/api/notification/list', {
    method: 'POST',
    data,
  });
}

export async function getUnreadCount() {
  return request<API.BaseResponseLong_>('/api/notification/unread/count', {
    method: 'GET',
  });
}

export async function markAsRead(id: number) {
  return request<API.BaseResponseBoolean_>(`/api/notification/read/${id}`, {
    method: 'POST',
  });
}

export async function markAllAsRead() {
  return request<API.BaseResponseBoolean_>('/api/notification/read/all', {
    method: 'POST',
  });
}

export async function deleteNotification(id: number) {
  return request<API.BaseResponseBoolean_>(`/api/notification/${id}`, {
    method: 'DELETE',
  });
}
