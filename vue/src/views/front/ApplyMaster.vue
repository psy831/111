<template>
  <div style="width: 800px; margin: 40px auto; min-height: 500px;">
    <el-card shadow="hover" style="border-radius: 10px;">
      <template #header>
        <div style="font-size: 20px; font-weight: bold; text-align: center; color: #333;">认领传承人档案</div>
      </template>
      <div style="padding: 20px 40px 0 0;">
        <el-form :model="data.form" label-width="150px">
          <el-form-item label="选择目标大师" required>
            <el-select v-model="data.form.inheritorId" placeholder="请选择您在现实中的传承人档案" style="width: 100%">
              <el-option
                  v-for="item in data.unclaimedList"
                  :key="item.id"
                  :label="item.name + ' - ' + item.heritageName"
                  :value="item.id">
              </el-option>
            </el-select>
            <div style="font-size: 12px; color: #999; margin-top: 5px; line-height: 1.5;">
              * 下拉列表仅显示平台目前“尚未被绑定”的大师档案。<br>
              * 认领审核通过后，该档案将与您的当前登录账号绑定，您将获得大师专属问答特权。
            </div>
          </el-form-item>

          <el-form-item label="联系电话" required>
            <el-input v-model="data.form.phone" placeholder="请输入您的手机号码，方便平台核实确认"></el-input>
          </el-form-item>

          <el-form-item label="身份证明材料" required>
            <el-upload
                class="avatar-uploader"
                :action="baseUrl + '/files/upload'"
                :show-file-list="false"
                :on-success="handleProofSuccess"
            >
              <img v-if="data.form.proof" :src="data.form.proof" class="avatar" style="width: 150px; height: 150px; display: block; border: 1px dashed #d9d9d9; border-radius: 6px; cursor: pointer; object-fit: cover;">
              <el-icon v-else class="avatar-uploader-icon" style="font-size: 28px; color: #8c939d; width: 150px; height: 150px; line-height: 150px; text-align: center; border: 1px dashed #d9d9d9; border-radius: 6px; cursor: pointer;"><Plus /></el-icon>
            </el-upload>
            <div style="font-size: 12px; color: #999; margin-top: 5px; line-height: 1.5;">
              * 请上传您手持本人身份证或非遗项目传承人证书的清晰照片。
            </div>
          </el-form-item>

          <el-form-item style="margin-top: 30px;">
            <el-button type="primary" @click="submitApply" style="width: 160px; font-size: 16px;">提 交 申 请</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <el-card shadow="hover" style="margin-top: 40px; border-radius: 10px;">
      <template #header>
        <div style="font-size: 18px; font-weight: bold; color: #333;">我的认领轨迹</div>
      </template>
      <el-table :data="data.myApplies" stripe border>
        <el-table-column prop="inheritorName" label="申请认领的大师" width="180"></el-table-column>
        <el-table-column prop="phone" label="预留电话" width="150"></el-table-column>
        <el-table-column prop="createTime" label="申请时间"></el-table-column>
        <el-table-column prop="status" label="审核状态" width="120" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.status === '待审核'" type="warning">待审核</el-tag>
            <el-tag v-else-if="scope.row.status === '已通过'" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已驳回</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="data.myApplies.length === 0" style="text-align: center; padding: 20px; color: #999;">您暂无认领记录</div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request.js'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const baseUrl = import.meta.env.VITE_BASE_URL

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  form: {},
  unclaimedList: [], // 尚未被认领的大师列表
  myApplies: []      // 我自己的申请记录
})

// 加载可认领的大师列表
const loadUnclaimedInheritors = () => {
  request.get('/inheritor/selectAll').then(res => {
    if (res.code === '200') {
      // 过滤出 userId 为空（未入驻）的数据
      data.unclaimedList = res.data.filter(item => !item.userId)
    }
  })
}

// 加载我的申请记录
const loadMyApplies = () => {
  request.get('/inheritorApply/selectAll', {
    params: { userId: data.user.id }
  }).then(res => {
    if (res.code === '200') {
      data.myApplies = res.data
    }
  })
}

// 图片上传成功
const handleProofSuccess = (res) => {
  if (res.code === '200') {
    data.form.proof = res.data
  } else {
    ElMessage.error('图片上传失败')
  }
}

// 提交申请
const submitApply = () => {
  if (!data.user.id) {
    ElMessage.warning('请先登录系统')
    return
  }
  if (!data.form.inheritorId) {
    ElMessage.warning('请选择要认领的大师档案')
    return
  }
  if (!data.form.proof) {
    ElMessage.warning('请上传证明材料')
    return
  }

  // 构建申请数据，附加当前登录用户ID和当前时间
  data.form.userId = data.user.id
  let now = new Date()
  data.form.createTime = now.getFullYear() + '-' + String(now.getMonth() + 1).padStart(2, '0') + '-' + String(now.getDate()).padStart(2, '0') + ' ' + String(now.getHours()).padStart(2, '0') + ':' + String(now.getMinutes()).padStart(2, '0')

  request.post('/inheritorApply/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('申请提交成功，请耐心等待管理员审核')
      data.form = {} // 清空表单
      loadMyApplies() // 刷新我的记录
    } else {
      ElMessage.error(res.msg)
    }
  })
}

onMounted(() => {
  if (data.user.id) {
    loadUnclaimedInheritors()
    loadMyApplies()
  } else {
    ElMessage.error('请登录后访问此页面')
  }
})
</script>

<style scoped>
/* 继承 element-plus 样式即可 */
</style>