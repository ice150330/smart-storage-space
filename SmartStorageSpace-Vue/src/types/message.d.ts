export interface Message {
  id: number
  userId: number
  messageType: '到期提醒' | '逾期提示' | '退款成功' | '系统通知'
  title: string
  content: string
  readStatus: boolean
  sendTime: string
}

export interface MessageQueryParams {
  page?: number
  pageSize?: number
  messageType?: string
  readStatus?: boolean
}

export interface MessageTemplate {
  id: number
  name: string
  type: string
  title: string
  content: string
}
