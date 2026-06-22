
    export default  [
  {
    "name": "首页",
    "isNav": true,
    "path": "/index/index",
    "component": () => import('@/views/index/index/index.vue')
  },
  {
    "name": "地图浏览",
    "isNav": true,
    "path": "/map/browse",
    "component": () => import('@/views/map/browse/browse.vue')
  },
  {
    "name": "绿化查询",
    "isNav": true,
    "path": "/greenery/index",
    "component": () => import('@/views/greenery/index/index.vue')
  },
  {
    "name": "绿化详情",
    "path": "/greenery/detail",
    "component": () => import('@/views/greenery/detail/detail.vue')
  },
  {
    "name": "平台资讯",
    "isNav": true,
    "path": "/news/index",
    "component": () => import('@/views/news/index/index.vue')
  },
  {
    "name": "资讯详情",
    "path": "/news/detail",
    "component": () => import('@/views/news/detail/detail.vue')
  },
  {
    "name": "通知公告详情",
    "path": "/notice/detail",
    "component": () => import('@/views/notice/detail/detail.vue')
  },
  {
    "name": "交流讨论",
    "isNav": true,
    "path": "/post/index",
    "component": () => import('@/views/post/index/index.vue')
  },
  {
    "name": "发布帖子",
    "path": "/post/create",
    "component": () => import('@/views/post/create/create.vue')
  },
  {
    "name": "帖子详情",
    "path": "/post/detail",
    "component": () => import('@/views/post/detail/detail.vue')
  },
  {
    "name": "留言反馈",
    "isNav": true,
    "path": "/feedback/index",
    "component": () => import('@/views/feedback/index/index.vue')
  },
  {
    "name": "个人中心",
    "isNav": true,
    "isUserMenu": true,
    "path": "/user/index",
    "component": () => import('@/views/user/index/index.vue')
  },
  {
    "name": "我的收藏",
    "isUserMenu": true,
    "path": "/user/collect",
    "component": () => import('@/views/user/collect/collect.vue')
  },
  {
    "name": "浏览历史",
    "isUserMenu": true,
    "path": "/user/history",
    "component": () => import('@/views/user/history/history.vue')
  },
  {
    "name": "我的帖子",
    "isUserMenu": true,
    "path": "/user/post",
    "component": () => import('@/views/user/post/post.vue')
  },
  {
    "name": "通知公告列表",
    "isNav": true,
    "path": "/notice/index",
    "component": () => import('@/views/notice/index/index.vue')
  }
]