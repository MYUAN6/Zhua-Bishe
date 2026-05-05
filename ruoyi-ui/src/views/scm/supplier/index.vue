<template>
  <div class="app-container scm-page">
    <el-form ref="queryForm" :model="queryParams" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="供应商" prop="supplierName">
        <el-input v-model="queryParams.supplierName" placeholder="请输入供应商名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="类别" prop="category">
        <el-select v-model="queryParams.category" placeholder="请选择类别" clearable>
          <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['scm:supplier:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['scm:supplier:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['scm:supplier:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['scm:supplier:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="supplierList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="编码" prop="supplierCode" min-width="120" />
      <el-table-column label="供应商名称" prop="supplierName" min-width="180" show-overflow-tooltip />
      <el-table-column label="类别" prop="category" width="110" />
      <el-table-column label="联系人" prop="contactName" width="100" />
      <el-table-column label="联系电话" prop="contactPhone" width="130" />
      <el-table-column label="评级" prop="rating" width="90" align="center">
        <template slot-scope="scope">
          <el-rate :value="Number(scope.row.rating || 0)" disabled :max="5" />
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" width="100" align="center">
        <template slot-scope="scope">
          <el-tag :type="statusType(scope.row.status)" size="mini">{{ statusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="合作次数" prop="cooperationCount" width="100" align="center" />
      <el-table-column label="最近合作" prop="lastCooperationTime" width="160" align="center">
        <template slot-scope="scope">{{ parseTime(scope.row.lastCooperationTime) || '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="150" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['scm:supplier:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['scm:supplier:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="720px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="供应商编码" prop="supplierCode">
              <el-input v-model="form.supplierCode" placeholder="请输入供应商编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商名称" prop="supplierName">
              <el-input v-model="form.supplierName" placeholder="请输入供应商名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类别" prop="category">
              <el-select v-model="form.category" placeholder="请选择类别" allow-create filterable default-first-option>
                <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio-button v-for="item in statusOptions" :key="item.value" :label="item.value">{{ item.label }}</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="form.contactName" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="评级" prop="rating">
              <el-rate v-model="form.rating" :max="5" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同编号" prop="contractNo">
              <el-input v-model="form.contractNo" placeholder="请输入合同编号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同周期">
              <el-date-picker v-model="contractRange" type="daterange" value-format="yyyy-MM-dd" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="地址" prop="address">
              <el-input v-model="form.address" placeholder="请输入地址" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listSupplier, getSupplier, delSupplier, addSupplier, updateSupplier } from '@/api/scm/supplier'

export default {
  name: 'ScmSupplier',
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      supplierList: [],
      title: '',
      open: false,
      contractRange: [],
      categoryOptions: ['生产商', '品牌商', '分销商', '物流服务商'],
      statusOptions: [
        { value: '0', label: '合作中', type: 'success' },
        { value: '1', label: '停用', type: 'info' },
        { value: '2', label: '观察', type: 'warning' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        supplierName: undefined,
        category: undefined,
        status: undefined
      },
      form: {},
      rules: {
        supplierCode: [{ required: true, message: '供应商编码不能为空', trigger: 'blur' }],
        supplierName: [{ required: true, message: '供应商名称不能为空', trigger: 'blur' }],
        category: [{ required: true, message: '类别不能为空', trigger: 'change' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listSupplier(this.queryParams).then(response => {
        this.supplierList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    statusText(value) {
      const item = this.statusOptions.find(item => item.value === value)
      return item ? item.label : value
    },
    statusType(value) {
      const item = this.statusOptions.find(item => item.value === value)
      return item ? item.type : ''
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.contractRange = []
      this.form = {
        supplierId: undefined,
        supplierCode: undefined,
        supplierName: undefined,
        category: undefined,
        contactName: undefined,
        contactPhone: undefined,
        email: undefined,
        rating: 4,
        status: '0',
        address: undefined,
        contractNo: undefined,
        contractStartDate: undefined,
        contractEndDate: undefined,
        remark: undefined
      }
      this.resetForm('form')
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.supplierId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增供应商'
    },
    handleUpdate(row) {
      this.reset()
      const supplierId = row.supplierId || this.ids
      getSupplier(supplierId).then(response => {
        this.form = response.data
        this.contractRange = response.data.contractStartDate && response.data.contractEndDate
          ? [response.data.contractStartDate, response.data.contractEndDate]
          : []
        this.open = true
        this.title = '修改供应商'
      })
    },
    submitForm() {
      if (this.contractRange && this.contractRange.length === 2) {
        this.form.contractStartDate = this.contractRange[0]
        this.form.contractEndDate = this.contractRange[1]
      }
      this.$refs.form.validate(valid => {
        if (!valid) return
        const action = this.form.supplierId ? updateSupplier : addSupplier
        action(this.form).then(() => {
          this.$modal.msgSuccess(this.form.supplierId ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        })
      })
    },
    handleDelete(row) {
      const supplierIds = row.supplierId || this.ids
      this.$modal.confirm('确认删除供应商编号为 "' + supplierIds + '" 的数据项？').then(() => {
        return delSupplier(supplierIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('scm/supplier/export', { ...this.queryParams }, `supplier_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>

<style scoped lang="scss">
.scm-page {
  .el-rate {
    height: 20px;
    line-height: 20px;
  }
}
</style>
