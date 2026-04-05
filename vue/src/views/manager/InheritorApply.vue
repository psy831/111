<template>
  <div>
    <div style="margin-bottom: 20px;">
      <el-select v-model="data.searchStatus" placeholder="请选择审核状态" clearable style="width: 200px; margin-right: 10px">
        <el-option label="待审核" value="待审核"></el-option>
        <el-option label="已通过" value="已通过"></el-option>
        <el-option label="已驳回" value="已驳回"></el-option>
      </el-select>
      <el-button type="primary" @click="load">搜索</el-button>
      <el-button type="info" @click="reset">重置</el-button>
    </div>

    <el-table :data="data.tableData" stripe border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
      <el-table-column prop="userName" label="申请人" width="120"></el-table-column>
      <el-table-column prop="inheritorName" label="申请认领的大师" width="150"></el-table-column>
      <el-table-column prop="phone" label="联系电话" width="150"></el-table-column>

      <el-table-column prop="proof" label="证明材料" width="120" align="center">
        <template #default="scope">
          <el-image
              v-if="scope.row.proof"
              :src="scope.row.proof"
              style="width: 60px; height: 60px; border-radius: 5px;"
              :preview-src-list="[scope.row.proof]"
              preview-teleported
          ></el-image>
          <span v-else style="color: #999">无材料</span>
        </template>
      </el-table-column>

      <el-table-column prop="createTime" label="申请时间" width="180"></el-table-column>

      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.status === '待审核'" type="warning">待审核</el-tag>
          <el-tag v-else-if="scope.row.status === '已通过'" type="success">已通过</el-tag>
          <el-tag v-else type="danger">已驳回</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="220" align="center">
        <template #default="scope">
          <div v-if="scope.row.status === '待审核'">
            <el-button size="small" type="success" @click="handleApprove(scope.row)">通过</el-button>
            <el-button size="small" type="warning" @click="handleReject(scope.row)">驳回</el-button>
          </div>
          <div v-else>
            <el-popconfirm title="确定删除该记录吗？" @confirm="handleDelete(scope.row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除记录</el-button>
              </template>
            </el-popconfirm>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <div style="margin-top: 20px;">
      <el-pagination
          @current-change="handleCurrentChange"
          :current-page="data.pageNum"
          :page-size="data.pageSize"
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

const data = reactive({
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  searchStatus: ''
})

// 加载表格数据
const load = () => {
  request.get('/inheritorApply/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      status: data.searchStatus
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

// 重置搜索
const reset = () => {
  data.searchStatus = ''
  load()
}

// 分页切换
const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}

// 审核通过
const handleApprove = (row) => {
  request.put('/inheritorApply/approve', row).then(res => {
    if (res.code === '200') {
      ElMessage.success('已通过审核，该用户已成功认领大师身份！')
      load() // 重新加载列表刷新状态
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 审核驳回
const handleReject = (row) => {
  request.put('/inheritorApply/reject', row).then(res => {
    if (res.code === '200') {
      ElMessage.warning('已驳回申请')
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 删除记录
const handleDelete = (id) => {
  request.delete('/inheritorApply/delete/' + id).then(res => {
    if (res.code === '200') {
      ElMessage.success('删除成功')
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 页面加载时执行
onMounted(() => {
  load()
})
</script>

<style scoped>
</style>