<template>
  <div class="main-content">
    <div class="header-section">
      <div class="title-box">
        <h2>活态传承人</h2>
        <p>薪火相传，生生不息，探寻非遗大师的匠心世界</p>
      </div>
      <div class="search-box">
        <el-input v-model="data.name" placeholder="输入传承人姓名寻访大师..." style="width: 400px; height: 45px" clearable @clear="load"></el-input>
        <el-button type="primary" style="height: 45px; margin-left: 10px; width: 100px; font-size: 16px;" @click="load">
          <el-icon style="margin-right: 5px"><Search /></el-icon> 寻 访
        </el-button>
      </div>
    </div>

    <div style="min-height: 400px;">
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in data.tableData" :key="item.id" style="margin-bottom: 25px;">
          <el-card :body-style="{ padding: '0px' }" class="inheritor-card" @click="navToDetail(item.id)">

            <div class="image-wrapper">
              <img :src="item.avatar || 'https://cube.elemecdn.com/e/fd/0fc7d20532fdaf769a25683617711png.png'" class="image" alt="">
              <div v-if="item.userId" class="badge active">🟢 平台已入驻</div>
              <div v-else class="badge inactive">待入驻</div>
            </div>

            <div style="padding: 15px;">
              <div class="name-box">
                <span class="name">{{ item.name }}</span>
                <el-tag size="small" type="warning" effect="plain" round>{{ item.heritageName }}</el-tag>
              </div>
              <div class="motto" :title="item.motto">{{ item.motto || '这位大师很低调，暂无简介...' }}</div>
            </div>

          </el-card>
        </el-col>
      </el-row>

      <div v-if="data.tableData.length === 0" style="text-align: center; margin-top: 80px;">
        <el-empty description="暂未寻访到相关的传承人"></el-empty>
      </div>
    </div>

    <div style="margin-top: 30px; display: flex; justify-content: center; padding-bottom: 40px;">
      <el-pagination
          @current-change="handleCurrentChange"
          :current-page="data.pageNum"
          :page-size="data.pageSize"
          background
          layout="total, prev, pager, next"
          :total="data.total">
      </el-pagination>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request.js'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import router from '@/router/index.js'

const data = reactive({
  name: '',
  tableData: [],
  pageNum: 1,
  pageSize: 12, // 前台展示建议用 4 的倍数，因为我们 span=6 一排正好 4 个
  total: 0
})

// 加载传承人数据
const load = () => {
  request.get('/inheritor/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list
      data.total = res.data.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 分页切换
const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}

// 跳转到传承人专属主页 (预留了路由)
const navToDetail = (id) => {
  router.push('/front/inheritorDetail?id=' + id)
}

onMounted(() => {
  load()
})
</script>

<style scoped>
.main-content {
  width: 1200px;
  margin: 0 auto;
}

.header-section {
  text-align: center;
  padding: 40px 0;
}

.title-box h2 {
  font-size: 32px;
  color: #333;
  margin-bottom: 10px;
  letter-spacing: 2px;
}

.title-box p {
  color: #666;
  font-size: 16px;
  margin-bottom: 30px;
}

.search-box {
  display: flex;
  justify-content: center;
}

/* 卡片整体样式与悬浮动效 */
.inheritor-card {
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 8px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}

.inheritor-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 30px rgba(0,0,0,0.15);
}

/* 图片区域 */
.image-wrapper {
  position: relative;
  height: 280px;
  overflow: hidden;
  background-color: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all 0.5s;
}

.inheritor-card:hover .image {
  transform: scale(1.05); /* 鼠标悬浮时图片轻微放大 */
}

/* 入驻状态标签 */
.badge {
  position: absolute;
  top: 15px;
  right: 15px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: bold;
  color: white;
  letter-spacing: 1px;
  z-index: 10;
}

.badge.active {
  background-color: rgba(103, 194, 58, 0.95);
  box-shadow: 0 2px 8px rgba(103, 194, 58, 0.4);
}

.badge.inactive {
  background-color: rgba(144, 147, 153, 0.9);
}

/* 文字信息区域 */
.name-box {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  margin-top: 5px;
}

.name {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.motto {
  color: #888;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.5;
}
</style>