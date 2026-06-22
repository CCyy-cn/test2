export default {
  "绿化管理员": {
    "name": "绿化管理员",
    "roleId": "4",
    "description": "负责绿化信息维护、分类管理、地图标注及维护计划与报告的处理",
    "menus": [
      {
        "name": "绿化管理员信息",
        "path": "/greenerymanager/edit"
      },
      {
        "name": "分类体系管理",
        "children": [
          {
            "name": "分类信息",
            "path": "/greenerycategory/index"
          }
        ]
      },
      {
        "name": "绿化信息管理",
        "children": [
          {
            "name": "信息管理",
            "path": "/greenery/index"
          },
          {
            "name": "区域管理",
            "path": "/greeneryarea/index"
          },
          {
            "name": "评论管理",
            "path": "/greenerycomment/index"
          }
        ]
      },
      {
        "name": "绿化维护",
        "children": [
          {
            "name": "我的维护",
            "path": "/maintenanceplan/index"
          },
          {
            "name": "报告管理",
            "path": "/maintenancereport/index"
          }
        ]
      },
      {
        "name": "地图标注管理",
        "children": [
          {
            "name": "标注点维护",
            "path": "/mapannotation/index"
          }
        ]
      }
    ]
  },
  "admin": {
    "name": "管理员",
    "roleId": "1",
    "description": "拥有系统全部权限",
    "menus": [
      {
        "name": "用户管理",
        "children": [
          {
            "name": "用户信息",
            "path": "/sys/usermanage"
          }
        ]
      },
      {
        "name": "系统管理",
        "children": [
          {
            "name": "轮播图管理",
            "path": "/carousel/index"
          },
          {
            "name": "资讯管理",
            "path": "/news/index"
          },
          {
            "name": "公告管理",
            "path": "/notice/index"
          }
        ]
      },
      {
        "name": "绿化管理员管理",
        "children": [
          {
            "name": "绿化管理员",
            "path": "/greenerymanager/index"
          }
        ]
      },
      {
        "name": "绿化分类管理",
        "children": [
          {
            "name": "分类信息",
            "path": "/greenerycategory/indexjumoz"
          }
        ]
      },
      {
        "name": "绿化区域管理",
        "children": [
          {
            "name": "绿化区域",
            "path": "/greeneryarea/indexevxxg"
          }
        ]
      },
      {
        "name": "绿化信息管理",
        "children": [
          {
            "name": "绿化信息",
            "path": "/greenery/indexgpraf"
          },
          {
            "name": "地图标注管理",
            "path": "/mapannotation/indexclqsn"
          },
          {
            "name": "绿化评论管理",
            "path": "/greenerycomment/indexsejwy"
          },
          {
            "name": "绿化收藏管理",
            "path": "/greenerycollect/index"
          },
          {
            "name": "浏览历史管理",
            "path": "/browsehistory/index"
          }
        ]
      },
      {
        "name": "绿化维护管理",
        "children": [
          {
            "name": "计划创建",
            "path": "/maintenanceplan/create"
          },
          {
            "name": "历史计划",
            "path": "/maintenanceplan/indexkfnas"
          },
          {
            "name": "报告审阅",
            "path": "/maintenancereport/indexcpwxr"
          }
        ]
      },
      {
        "name": "交流讨论管理",
        "children": [
          {
            "name": "帖子管理",
            "path": "/post/index"
          },
          {
            "name": "评论管理",
            "path": "/postcomment/index"
          }
        ]
      },
      {
        "name": "留言反馈",
        "children": [
          {
            "name": "反馈回复",
            "path": "/feedback/index"
          }
        ]
      }
    ]
  }
}
