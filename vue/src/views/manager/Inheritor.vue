<template>
  <div>
    <div style="margin-bottom: 20px;">
      <el-input v-model="data.searchName" placeholder="请输入传承人姓名" style="width: 200px; margin-right: 10px"></el-input>
      <el-button type="primary" @click="load">搜索</el-button>
      <el-button type="info" @click="reset">重置</el-button>
      <el-button type="success" @click="handleAdd">新增传承人</el-button>
    </div>

    <el-table :data="data.tableData" stripe border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
      <el-table-column prop="avatar" label="照片" width="100" align="center">
        <template #default="scope">
          <el-image v-if="scope.row.avatar" :src="scope.row.avatar" style="width: 50px; height: 50px; border-radius: 5px;" :preview-src-list="[scope.row.avatar]" preview-teleported></el-image>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名" width="120"></el-table-column>
      <el-table-column prop="heritageName" label="关联非遗项目" width="150"></el-table-column>
      <el-table-column prop="userName" label="绑定系统账号" width="120">
        <template #default="scope">
          <el-tag v-if="scope.row.userName" type="success">{{ scope.row.userName }}</el-tag>
          <el-tag v-else type="info">未入驻</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="motto" label="一句话简介" show-overflow-tooltip></el-table-column>
      <el-table-column label="视频" width="100" align="center">
        <template #default="scope">
          <el-link v-if="scope.row.videoUrl" type="primary" :href="scope.row.videoUrl" target="_blank">查看视频</el-link>
          <span v-else style="color: #999">暂无</span>
        </template>
      </el-table-column>

      <el-table-column label="操作" width="180" align="center">
        <template #default="scope">
          <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
          <el-popconfirm title="确定删除吗？" @confirm="handleDelete(scope.row.id)">
            <template #reference>
              <el-button size="small" type="danger">删除</el-button>
            </template>
          </el-popconfirm>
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

    <el-dialog :title="data.form.id ? '编辑传承人' : '新增传承人'" v-model="data.dialogVisible" width="50%">
      <el-form :model="data.form" label-width="120px" style="padding-right: 40px">
        <el-form-item label="传承人姓名">
          <el-input v-model="data.form.name" placeholder="请输入姓名"></el-input>
        </el-form-item>

        <el-form-item label="传承人照片">
          <el-upload
              class="avatar-uploader"
              :action="baseUrl + '/files/upload'"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
          >
            <img v-if="data.form.avatar" :src="data.form.avatar" class="avatar" style="width: 100px; height: 100px; display: block; border: 1px dashed #d9d9d9; border-radius: 6px; cursor: pointer;">
            <el-icon v-else class="avatar-uploader-icon" style="font-size: 28px; color: #8c939d; width: 100px; height: 100px; line-height: 100px; text-align: center; border: 1px dashed #d9d9d9; border-radius: 6px; cursor: pointer;"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="关联非遗项目">
          <el-select v-model="data.form.heritageId" placeholder="请选择非遗项目" style="width: 100%">
            <el-option v-for="item in data.heritageList" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="绑定系统账号">
          <el-select v-model="data.form.userId" placeholder="请选择绑定的普通用户 (可留空)" clearable style="width: 100%">
            <el-option v-for="item in data.userList" :key="item.id" :label="item.username + ' (' + item.name + ')'" :value="item.id"></el-option>
          </el-select>
          <div style="font-size: 12px; color: #999; margin-top: 5px;">* 绑定账号后，该用户将在前台拥有大师专属的互动回复权限</div>
        </el-form-item>

        <el-form-item label="一句话简介">
          <el-input v-model="data.form.motto" placeholder="如：择一事，终一生"></el-input>
        </el-form-item>

        <el-form-item label="展示视频">
          <el-upload
              :action="baseUrl + '/files/upload'"
              :show-file-list="false"
              :on-success="handleVideoSuccess"
          >
            <el-button type="primary" plain>点击上传视频</el-button>
          </el-upload>
          <div v-if="data.form.videoUrl" style="margin-top: 10px; color: #67c23a;">视频已上传成功</div>
        </el-form-item>

        <el-form-item label="生平详细介绍">
          <el-input type="textarea" :rows="6" v-model="data.form.content" placeholder="请输入详细图文介绍"></el-input>
        </el-form-item>

      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="save">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request.js'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const baseUrl = import.meta.env.VITE_BASE_URL

const data = reactive({
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  searchName: '',
  dialogVisible: false,
  form: {},
  heritageList: [], // 非遗项目下拉列表
  userList: []      // 普通用户下拉列表
})

// 加载表格数据
const load = () => {
  request.get('/inheritor/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.searchName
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

// 加载非遗项目字典
const loadHeritages = () => {
  request.get('/heritage/selectAll').then(res => {
    if (res.code === '200') {
      data.heritageList = res.data
    }
  })
}

// 加载用户字典
const loadUsers = () => {
  request.get('/user/selectAll').then(res => {
    if (res.code === '200') {
      data.userList = res.data
    }
  })
}

// 重置搜索
const reset = () => {
  data.searchName = ''
  load()
}

// 分页切换
const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}

// 打开新增弹窗
const handleAdd = () => {
  data.form = {}
  data.dialogVisible = true
}

// 打开编辑弹窗
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.dialogVisible = true
}

// 保存 (新增或更新)
const save = () => {
  let url = data.form.id ? '/inheritor/update' : '/inheritor/add'
  let method = data.form.id ? 'put' : 'post'
  request[method](url, data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功')
      data.dialogVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 删除
const handleDelete = (id) => {
  request.delete('/inheritor/delete/' + id).then(res => {
    if (res.code === '200') {
      ElMessage.success('删除成功')
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 照片上传成功回调
const handleAvatarSuccess = (res) => {
  if (res.code === '200') {
    data.form.avatar = res.data
  } else {
    ElMessage.error('上传失败')
  }
}

// 视频上传成功回调
const handleVideoSuccess = (res) => {
  if (res.code === '200') {
    data.form.videoUrl = res.data
  } else {
    ElMessage.error('上传失败')
  }
}

// 页面加载时执行
onMounted(() => {
  load()
  loadHeritages()
  loadUsers()
})
</script>

<style scoped>

</style>