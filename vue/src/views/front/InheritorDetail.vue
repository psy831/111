<template>
  <div class="detail-container">
    <div class="master-header">
      <div class="header-content">
        <el-avatar :size="100" :src="data.inheritor.avatar || 'https://cube.elemecdn.com/e/fd/0fc7d20532fdaf769a25683617711png.png'" style="border: 4px solid white; box-shadow: 0 4px 12px rgba(0,0,0,0.1);"></el-avatar>
        <div class="master-info">
          <div style="display: flex; align-items: center; gap: 15px; margin-bottom: 10px;">
            <span class="master-name">{{ data.inheritor.name }}</span>
            <el-tag v-if="data.inheritor.userId" type="success" effect="dark" round>🟢 平台已入驻</el-tag>
            <el-tag v-else type="info" effect="dark" round>待入驻</el-tag>
            <el-tag type="warning" round>{{ data.inheritor.heritageName }}</el-tag>
          </div>
          <div class="master-motto">“ {{ data.inheritor.motto || '择一事，终一生' }} ”</div>
        </div>
      </div>
    </div>

    <el-row :gutter="30" style="margin-top: 30px;">
      <el-col :span="16">
        <el-card shadow="hover" class="content-card">
          <template #header>
            <div class="card-title">大师风采与技艺展示</div>
          </template>

          <div v-if="data.inheritor.videoUrl" class="video-box">
            <video :src="data.inheritor.videoUrl" controls class="master-video"></video>
          </div>
          <div v-else-if="!data.inheritor.content" style="color: #999; text-align: center; padding: 40px 0;">
            暂无技艺展示视频
          </div>

          <div class="rich-text-content" v-html="data.inheritor.content"></div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover" class="content-card" style="background-color: #fcfcfc;">
          <template #header>
            <div class="card-title">传承项目简介</div>
          </template>
          <div style="line-height: 1.8; color: #555; text-indent: 2em; text-align: justify;">
            {{ data.heritageInfo?.introduce || '该项目暂无简介信息...' }}
          </div>
          <div style="margin-top: 20px; text-align: center;" v-if="data.heritageInfo?.id">
            <el-button type="primary" plain @click="$router.push('/front/heritageDetail?id=' + data.heritageInfo.id)">
              查看非遗项目详情
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="hover" class="qa-section" style="margin-top: 30px; margin-bottom: 50px;">
      <template #header>
        <div class="card-title">
          <span>师徒互动大厅</span>
        </div>
      </template>

      <div class="qa-input-box">
        <el-input
            v-model="data.commentText"
            type="textarea"
            :rows="3"
            :placeholder="getInputPlaceholder()"
            maxlength="200"
            :disabled="!data.inheritor.userId"
            show-word-limit>
        </el-input>
        <div style="text-align: right; margin-top: 10px;">
          <el-button
              type="primary"
              @click="submitComment"
              :disabled="!data.inheritor.userId">
            {{ getBtnText() }}
          </el-button>
        </div>
      </div>

      <div class="qa-list">
        <div v-if="data.comments.length === 0" style="text-align: center; color: #999; padding: 30px 0;">
          暂无互动留言，快来抢沙发吧！
        </div>

        <div v-for="item in data.comments" :key="item.id" class="qa-item">
          <div class="question-box">
            <div class="user-info-wrapper">
              <div class="user-info">
                <el-avatar :size="30" :src="item.userAvatar"></el-avatar>
                <span class="username">{{ item.userName }}</span>
                <el-tag v-if="item.userId === data.inheritor.userId" size="small" type="danger" effect="dark" style="margin-left: 5px;">大师本尊</el-tag>
                <span class="time">{{ item.createTime }}</span>
              </div>

              <div v-if="data.user.id === item.userId || data.user.id === data.inheritor.userId">
                <el-popconfirm title="确定要删除这条留言吗？" @confirm="deleteComment(item.id)">
                  <template #reference>
                    <el-button type="danger" link style="font-size: 13px;">删除留言</el-button>
                  </template>
                </el-popconfirm>
              </div>
            </div>

            <div class="question-content">{{ item.content }}</div>
          </div>

          <div v-if="item.replyContent" class="reply-box">
            <div class="reply-header">
              <span class="master-label">👑 大师官方回复</span>
              <span class="time">{{ item.replyTime }}</span>
            </div>
            <div class="reply-content">{{ item.replyContent }}</div>
          </div>

          <div v-if="!item.replyContent && data.user.id === data.inheritor.userId && item.userId !== data.inheritor.userId" style="margin-top: 10px; text-align: right;">
            <el-button size="small" type="success" @click="openReplyDialog(item)">👑 回复求学</el-button>
          </div>

          <el-divider border-style="dashed"></el-divider>
        </div>
      </div>
    </el-card>

    <el-dialog title="回复学生提问" v-model="data.replyDialogVisible" width="40%">
      <el-input type="textarea" :rows="4" v-model="data.replyText" placeholder="请输入您的解答..."></el-input>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.replyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReply">提交解答</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request.js'
import { ElMessage } from 'element-plus'

const route = useRoute()

const data = reactive({
  inheritorId: route.query.id,
  inheritor: {},
  heritageInfo: {},
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),

  comments: [],
  commentText: '',
  replyDialogVisible: false,
  replyText: '',
  currentCommentId: null
})

// 动态获取输入框提示语
const getInputPlaceholder = () => {
  if (!data.inheritor.userId) return '该大师暂未开通线上互动，您的留言将作为寻访意向由平台代为转达...'
  // 如果当前登录人是大师本尊
  if (data.user.id === data.inheritor.userId) return '您是本尊，在此发布您的心得或对徒弟们的寄语吧...'
  return '向大师请教些什么吧...'
}

// 动态获取按钮文字
const getBtnText = () => {
  if (!data.inheritor.userId) return '大 师 暂 未 入 驻'
  if (data.user.id === data.inheritor.userId) return '发 布 寄 语'
  return '发 送 留 言'
}

// 加载大师详情
const loadInheritor = () => {
  request.get('/inheritor/selectById/' + data.inheritorId).then(res => {
    if (res.code === '200') {
      data.inheritor = res.data || {}
      if (data.inheritor.heritageId) {
        loadHeritageInfo(data.inheritor.heritageId)
      }
    }
  })
}

// 加载非遗详情
const loadHeritageInfo = (heritageId) => {
  request.get('/heritage/selectById/' + heritageId).then(res => {
    if (res.code === '200') {
      data.heritageInfo = res.data || {}
    }
  })
}

// 加载问答列表
const loadComments = () => {
  request.get('/inheritorComment/selectAll', {
    params: { inheritorId: data.inheritorId }
  }).then(res => {
    if (res.code === '200') {
      data.comments = res.data
    }
  })
}

// 提交留言 / 寄语
const submitComment = () => {
  if (!data.user.id) {
    ElMessage.warning('请先登录系统')
    return
  }
  if (!data.commentText.trim()) {
    ElMessage.warning('内容不能为空')
    return
  }

  let commentData = {
    inheritorId: data.inheritorId,
    userId: data.user.id,
    content: data.commentText
  }

  request.post('/inheritorComment/add', commentData).then(res => {
    if (res.code === '200') {
      ElMessage.success('发布成功！')
      data.commentText = ''
      loadComments()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 删除留言
const deleteComment = (id) => {
  request.delete('/inheritorComment/delete/' + id).then(res => {
    if (res.code === '200') {
      ElMessage.success('删除成功')
      loadComments()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 大师点击“回复求学”
const openReplyDialog = (comment) => {
  data.currentCommentId = comment.id
  data.replyText = ''
  data.replyDialogVisible = true
}

// 大师提交回复
const submitReply = () => {
  if (!data.replyText.trim()) {
    ElMessage.warning('回复内容不能为空')
    return
  }

  let replyData = {
    id: data.currentCommentId,
    replyContent: data.replyText
  }

  request.put('/inheritorComment/update', replyData).then(res => {
    if (res.code === '200') {
      ElMessage.success('解答成功！')
      data.replyDialogVisible = false
      loadComments()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

onMounted(() => {
  loadInheritor()
  loadComments()
})
</script>

<style scoped>
.detail-container {
  width: 1100px;
  margin: 0 auto;
}

.master-header {
  margin-top: 20px;
  background: linear-gradient(135deg, #fdfbfb 0%, #ebedee 100%);
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 30px;
}

.master-name {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.master-motto {
  font-size: 18px;
  color: #666;
  font-style: italic;
  font-family: "楷体", "KaiTi", serif;
}

.card-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.video-box {
  width: 100%;
  margin-bottom: 20px;
}

.master-video {
  width: 100%;
  max-height: 450px;
  border-radius: 8px;
  background-color: #000;
}

.rich-text-content {
  line-height: 1.8;
  color: #444;
  font-size: 15px;
}

.qa-input-box {
  background-color: #fafafa;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

.qa-list {
  margin-top: 30px;
}

.qa-item {
  margin-bottom: 20px;
}

.question-box {
  margin-bottom: 15px;
}

/* Flex布局将用户信息和删除按钮分列两端 */
.user-info-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.username {
  font-weight: bold;
  color: #409EFF;
  font-size: 14px;
}

.time {
  color: #999;
  font-size: 12px;
  margin-left: 5px;
}

.question-content {
  font-size: 15px;
  color: #333;
  line-height: 1.6;
  margin-left: 40px;
}

.reply-box {
  margin-left: 40px;
  background-color: #fdf6ec;
  border-left: 4px solid #e6a23c;
  padding: 15px;
  border-radius: 4px;
}

.reply-header {
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.master-label {
  font-size: 13px;
  color: #e6a23c;
  font-weight: bold;
}

.reply-content {
  font-size: 14px;
  color: #555;
  line-height: 1.6;
}
</style>