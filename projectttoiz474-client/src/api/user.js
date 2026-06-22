import { request } from '@/http/index';
export default class UserService {
  static async getUserData(params) {
    return request('/basic/getwebsiteinfo', params, 'get')
  }
}
