<template>
  <div style="width: 60%; margin: 0 auto; padding: 20px 0; min-height: 100vh">
    <div class="card" style="margin-bottom: 20px">
      <div style="display: flex; grid-gap: 20px">
        <img :src="data.activity.img" alt="" style="width: 300px; height: 300px; border-radius: 5px">
        <div style="flex: 1">
          <div style="font-size: 24px; margin-bottom: 20px; display: flex; align-items: center">
            <div style="flex: 1">{{ data.activity.name }}</div>
            <div style="cursor: pointer" @click="addCollect">
              <span v-if="!data.activity.userCollect" style="font-size: 14px"><el-icon style="position: relative; top: 3px" size="18" color="#666"><Star /></el-icon>收藏</span>
              <span v-else style="font-size: 14px; color: red"><el-icon style="position: relative; top: 3px" size="18" color="red"><StarFilled /></el-icon>取消收藏</span>
            </div>
          </div>
          <div style="font-size: 16px; color: #666; display: flex; align-items: center; margin-bottom: 20px">
            <span style="margin-right: 20px">时间：{{ data.activity.startTime }} ~ {{ data.activity.endTime }}</span>
            <el-tag :type="computedTagType">{{ computedStatus }}</el-tag>
          </div>
          <div style="margin-bottom: 20px; color: #666">报名人数：{{ data.activity.num }}</div>
          <div style="line-height: 24px; font-size: 16px; margin-bottom: 40px">{{ data.activity.introduce }}</div>
          <div>
            <el-button
                @click="handleAdd"
                :disabled="computedStatus === '已结束' || data.myEnrollStatus === '待审核' || data.myEnrollStatus === '审核通过'"
                style="width: 100px; height: 40px"
                :type="data.myEnrollStatus === '审核通过' ? 'success' : 'primary'">
              {{ getButtonText() }}
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div>
      <el-tabs v-model="data.activeName">
        <el-tab-pane label="活动详情" name="活动详情">
          <div v-html="data.activity.content"></div>
        </el-tab-pane>
        <el-tab-pane label="用户评价" name="用户评价">
          <div class="card">

            <div v-if="data.myEnrollStatus === '审核通过'" style="margin-bottom: 20px; padding-bottom: 20px; border-bottom: 1px solid #eee">
              <el-input type="textarea" :rows="3" v-model="data.evaluateContent" placeholder="您已成功参与该活动，请写下您的感受吧..."></el-input>
              <div style="text-align: right; margin-top: 10px;">
                <el-button type="primary" @click="submitEvaluate">发布评价</el-button>
              </div>
            </div>
            <div v-else style="margin-bottom: 20px; color: #E6A23C; font-size: 14px; padding-bottom: 20px; border-bottom: 1px solid #eee">
              提示：报名参与该活动且管理员审核通过后，方可在此处发表评价。
            </div>

            <div v-for="item in data.evaluateList" :key="item.id" style="margin-bottom: 20px; padding-bottom: 20px; border-bottom: 1px solid #eee">
              <div style="display: flex; align-items: flex-start; grid-gap: 20px">
                <img style="width: 50px; height: 50px; border-radius: 50%; display: block" :src="item.userAvatar" alt="">
                <div style="flex: 1">
                  <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px">
                    <div style="color: #666;">{{ item.userName }} <span style="margin-left: 10px">{{ item.time }}</span></div>
                    <div v-if="data.user.id === item.userId || data.user.role === 'ADMIN'">
                      <el-popconfirm title="确定要删除这条评价吗？" @confirm="deleteEvaluate(item.id)">
                        <template #reference><el-button type="danger" link style="font-size: 13px;">删除</el-button></template>
                      </el-popconfirm>
                    </div>
                  </div>
                  <div>{{ item.content }}</div>
                </div>
              </div>
            </div>

            <div v-if="data.total">
              <el-pagination @current-change="loadEvaluate" layout="total, prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog title="报名信息" v-model="data.formVisible" width="40%" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="70px" style="padding: 20px">
        <el-form-item label="报名时间">
          <div>{{ data.activity.startTime }} ~ {{ data.activity.endTime }}</div>
        </el-form-item>
        <el-form-item prop="name" label="姓名">
          <el-input v-model="data.form.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item prop="phone" label="电话">
          <el-input v-model="data.form.phone" placeholder="请输入电话"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="add">确 定</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { reactive, ref, computed } from "vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";
import {ElMessage} from "element-plus";
import { Star, StarFilled } from '@element-plus/icons-vue'

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  id: router.currentRoute.value.query.id,
  activity: {},
  activeName: '活动详情',
  formVisible: false,
  form: {},
  rules: {
    name: [
      { required: true, message: '请输入姓名', trigger: 'blur' }
    ],
    phone: [
      { required: true, message: '请输入电话', trigger: 'blur' }
    ]
  },
  pageNum: 1,
  pageSize: 5,
  total: 0,
  evaluateList: [],

  myEnrollStatus: '未报名',
  evaluateContent: ''
})

const formRef = ref()

const computedStatus = computed(() => {
  if (!data.activity.startTime || !data.activity.endTime) return ''
  const now = new Date().getTime()
  const start = new Date(data.activity.startTime.replace(/-/g, '/')).getTime()
  const end = new Date(data.activity.endTime.replace(/-/g, '/')).getTime()
  if (now < start) return '报名中'
  if (now >= start && now <= end) return '进行中'
  return '已结束'
})

const computedTagType = computed(() => {
  if (computedStatus.value === '报名中') return 'success'
  if (computedStatus.value === '进行中') return 'primary'
  return 'danger'
})

const getButtonText = () => {
  if (computedStatus.value === '已结束') return '已结束'
  if (data.myEnrollStatus === '待审核') return '审核中...'
  if (data.myEnrollStatus === '审核通过') return '已报名'
  return '我要报名' // 只要没结束且未报名，不管是"报名中"还是"进行中"，都是这个字
}

// 核心修复点：前端二次过滤规避后端Bug
const checkEnrollStatus = () => {
  if (!data.user.id) return
  request.get('/enroll/selectAll', {
    params: { activityId: data.id } // 查出该活动的所有报名
  }).then(res => {
    if (res.code === '200' && res.data) {
      // 强行用前端寻找当前登录用户ID，排查别人报名的干扰
      const myRecord = res.data.find(item => item.userId === data.user.id)
      if (myRecord) {
        data.myEnrollStatus = myRecord.status
      } else {
        data.myEnrollStatus = '未报名'
      }
    }
  })
}

const submitEvaluate = () => {
  if (!data.evaluateContent.trim()) {
    ElMessage.warning('评价内容不能为空')
    return
  }
  let evalData = { activityId: data.id, userId: data.user.id, content: data.evaluateContent }
  request.post('/evaluate/add', evalData).then(res => {
    if (res.code === '200') {
      ElMessage.success('评价发布成功')
      data.evaluateContent = ''
      loadEvaluate()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const deleteEvaluate = (id) => {
  request.delete('/evaluate/delete/' + id).then(res => {
    if (res.code === '200') {
      ElMessage.success('删除成功')
      loadEvaluate()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const addCollect = () => {
  request.post('/collect/add', { userId: data.user.id, activityId: data.id }).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadActivity()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const loadEvaluate = () => {
  request.get('/evaluate/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      activityId: data.id
    }
  }).then(res => {
    data.evaluateList = res.data?.list
    data.total = res.data.total
  })
}

const loadActivity = () => {
  request.get('/activity/selectById/' + data.id).then(res => {
    data.activity = res.data
  })
}

const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

const add = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.userId = data.user.id
      data.form.activityId = data.activity.id
      request.post('/enroll/add', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success('操作成功')
          data.formVisible = false
          checkEnrollStatus()
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

loadEvaluate()
loadActivity()
checkEnrollStatus()
</script>

<style>

</style>