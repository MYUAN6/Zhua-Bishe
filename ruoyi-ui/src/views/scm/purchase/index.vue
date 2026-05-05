<template>
  <div class="app-container">
    <el-form ref="queryForm" :model="queryParams" size="small" :inline="true" v-show="showSearch" label-width="86px">
      <el-form-item label="采购单号" prop="purchaseNo">
        <el-input v-model="queryParams.purchaseNo" placeholder="请输入采购单号" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="供应商" prop="supplierId">
        <el-select v-model="queryParams.supplierId" placeholder="请选择供应商" clearable filterable>
          <el-option v-for="item in supplierOptions" :key="item.supplierId" :label="item.supplierName" :value="item.supplierId" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="orderStatus">
        <el-select v-model="queryParams.orderStatus" placeholder="请选择状态" clearable>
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
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['scm:purchase:add']">新增计划</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['scm:purchase:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['scm:purchase:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['scm:purchase:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="purchaseList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="采购单号" prop="purchaseNo" width="170" />
      <el-table-column label="供应商" prop="supplierName" min-width="160" show-overflow-tooltip />
      <el-table-column label="商品" prop="productName" min-width="170" show-overflow-tooltip />
      <el-table-column label="仓库" prop="warehouseName" min-width="130" show-overflow-tooltip />
      <el-table-column label="采购数" prop="purchaseQuantity" width="90" align="right" />
      <el-table-column label="实收" prop="receivedQuantity" width="80" align="right" />
      <el-table-column label="合格" prop="qualifiedQuantity" width="80" align="right" />
      <el-table-column label="金额" prop="totalAmount" width="110" align="right" />
      <el-table-column label="状态" prop="orderStatus" width="110" align="center">
        <template slot-scope="scope">
          <el-tag :type="statusType(scope.row.orderStatus)" size="mini">{{ statusText(scope.row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="物流单号" prop="logisticsNo" width="130" show-overflow-tooltip />
      <el-table-column label="创建时间" prop="createTime" width="160" align="center">
        <template slot-scope="scope">{{ parseTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="250" fixed="right" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button v-if="['0', '3'].includes(scope.row.orderStatus)" size="mini" type="text" icon="el-icon-position" @click="handleSubmit(scope.row)" v-hasPermi="['scm:purchase:submit']">提交</el-button>
          <el-button v-if="scope.row.orderStatus === '1'" size="mini" type="text" icon="el-icon-check" @click="handleApprove(scope.row)" v-hasPermi="['scm:purchase:approve']">通过</el-button>
          <el-button v-if="scope.row.orderStatus === '1'" size="mini" type="text" icon="el-icon-close" @click="handleReject(scope.row)" v-hasPermi="['scm:purchase:approve']">驳回</el-button>
          <el-button v-if="['2', '4'].includes(scope.row.orderStatus)" size="mini" type="text" icon="el-icon-truck" @click="openReceive(scope.row)" v-hasPermi="['scm:purchase:receive']">到货</el-button>
          <el-button v-if="scope.row.orderStatus === '5'" size="mini" type="text" icon="el-icon-finished" @click="openInspect(scope.row)" v-hasPermi="['scm:purchase:inspect']">质检</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['scm:purchase:edit']">修改</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="720px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="form.supplierId" placeholder="请选择供应商" filterable>
                <el-option v-for="item in supplierOptions" :key="item.supplierId" :label="item.supplierName" :value="item.supplierId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品" prop="productId">
              <el-select v-model="form.productId" placeholder="请选择商品" filterable @change="handleProductChange">
                <el-option v-for="item in productOptions" :key="item.productId" :label="item.skuCode + ' / ' + item.productName" :value="item.productId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入库仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" placeholder="请选择仓库" filterable>
                <el-option v-for="item in warehouseOptions" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计划到货" prop="plannedArrivalDate">
              <el-date-picker v-model="form.plannedArrivalDate" type="date" value-format="yyyy-MM-dd" placeholder="请选择日期" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="采购数量" prop="purchaseQuantity">
              <el-input-number v-model="form.purchaseQuantity" :min="1" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="采购单价" prop="unitPrice">
              <el-input-number v-model="form.unitPrice" :min="0" :precision="2" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态" prop="orderStatus">
              <el-select v-model="form.orderStatus" disabled>
                <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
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

    <el-dialog title="到货登记" :visible.sync="receiveOpen" width="520px" append-to-body>
      <el-form ref="receiveForm" :model="receiveForm" label-width="96px">
        <el-form-item label="实收数量">
          <el-input-number v-model="receiveForm.receivedQuantity" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="物流公司">
          <el-input v-model="receiveForm.logisticsCompany" placeholder="请输入物流公司" />
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="receiveForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitReceive">确 定</el-button>
        <el-button @click="receiveOpen = false">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="质检入库" :visible.sync="inspectOpen" width="520px" append-to-body>
      <el-form ref="inspectForm" :model="inspectForm" label-width="96px">
        <el-form-item label="合格数量">
          <el-input-number v-model="inspectForm.qualifiedQuantity" :min="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="入库库位">
          <el-input v-model="inspectForm.locationCode" placeholder="请输入入库库位" />
        </el-form-item>
        <el-form-item label="质检结果">
          <el-input v-model="inspectForm.qualityResult" type="textarea" placeholder="请输入质检结果" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitInspect">确 定</el-button>
        <el-button @click="inspectOpen = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listPurchase, getPurchase, delPurchase, addPurchase, updatePurchase, submitPurchase, approvePurchase, rejectPurchase, receivePurchase, inspectPurchase } from '@/api/scm/purchase'
import { optionSupplier } from '@/api/scm/supplier'
import { optionProduct } from '@/api/scm/product'
import { optionWarehouse } from '@/api/scm/warehouse'

export default {
  name: 'ScmPurchase',
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      purchaseList: [],
      supplierOptions: [],
      productOptions: [],
      warehouseOptions: [],
      title: '',
      open: false,
      receiveOpen: false,
      inspectOpen: false,
      receiveForm: {},
      inspectForm: {},
      statusOptions: [
        { value: '0', label: '草稿', type: 'info' },
        { value: '1', label: '待审批', type: 'warning' },
        { value: '2', label: '已通过', type: 'success' },
        { value: '3', label: '已驳回', type: 'danger' },
        { value: '4', label: '运输中', type: 'primary' },
        { value: '5', label: '已到货', type: 'warning' },
        { value: '6', label: '已入库', type: 'success' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        purchaseNo: undefined,
        supplierId: undefined,
        orderStatus: undefined
      },
      form: {},
      rules: {
        supplierId: [{ required: true, message: '供应商不能为空', trigger: 'change' }],
        productId: [{ required: true, message: '商品不能为空', trigger: 'change' }],
        warehouseId: [{ required: true, message: '仓库不能为空', trigger: 'change' }],
        purchaseQuantity: [{ required: true, message: '采购数量不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadOptions()
    this.getList()
  },
  methods: {
    loadOptions() {
      Promise.all([optionSupplier(), optionProduct(), optionWarehouse()]).then(([suppliers, products, warehouses]) => {
        this.supplierOptions = suppliers.data || []
        this.productOptions = products.data || []
        this.warehouseOptions = warehouses.data || []
      })
    },
    getList() {
      this.loading = true
      listPurchase(this.queryParams).then(response => {
        this.purchaseList = response.rows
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
    handleProductChange(productId) {
      const product = this.productOptions.find(item => item.productId === productId)
      if (product) this.form.unitPrice = Number(product.purchasePrice || 0)
    },
    reset() {
      this.form = {
        purchaseId: undefined,
        supplierId: undefined,
        productId: undefined,
        warehouseId: undefined,
        purchaseQuantity: 1,
        unitPrice: 0,
        orderStatus: '0',
        plannedArrivalDate: undefined,
        remark: undefined
      }
      this.resetForm('form')
    },
    cancel() {
      this.open = false
      this.reset()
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
      this.ids = selection.map(item => item.purchaseId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增采购计划'
    },
    handleUpdate(row) {
      this.reset()
      const purchaseId = row.purchaseId || this.ids
      getPurchase(purchaseId).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改采购单'
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        const action = this.form.purchaseId ? updatePurchase : addPurchase
        action(this.form).then(() => {
          this.$modal.msgSuccess(this.form.purchaseId ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        })
      })
    },
    handleDelete(row) {
      const purchaseIds = row.purchaseId || this.ids
      this.$modal.confirm('确认删除采购单编号为 "' + purchaseIds + '" 的数据项？').then(() => delPurchase(purchaseIds)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleSubmit(row) {
      this.$modal.confirm('确认提交采购单 "' + row.purchaseNo + '" 进入审批？').then(() => submitPurchase(row.purchaseId)).then(() => {
        this.getList()
        this.$modal.msgSuccess('提交成功')
      }).catch(() => {})
    },
    handleApprove(row) {
      this.$modal.confirm('确认通过采购单 "' + row.purchaseNo + '"？').then(() => approvePurchase(row.purchaseId)).then(() => {
        this.getList()
        this.$modal.msgSuccess('审批通过')
      }).catch(() => {})
    },
    handleReject(row) {
      this.$modal.confirm('确认驳回采购单 "' + row.purchaseNo + '"？').then(() => rejectPurchase(row.purchaseId)).then(() => {
        this.getList()
        this.$modal.msgSuccess('已驳回')
      }).catch(() => {})
    },
    openReceive(row) {
      this.receiveForm = {
        purchaseId: row.purchaseId,
        receivedQuantity: row.purchaseQuantity,
        logisticsCompany: row.logisticsCompany,
        logisticsNo: row.logisticsNo
      }
      this.receiveOpen = true
    },
    submitReceive() {
      receivePurchase(this.receiveForm).then(() => {
        this.receiveOpen = false
        this.getList()
        this.$modal.msgSuccess('到货登记成功')
      })
    },
    openInspect(row) {
      this.inspectForm = {
        purchaseId: row.purchaseId,
        qualifiedQuantity: row.receivedQuantity || row.purchaseQuantity,
        locationCode: row.locationCode || 'A-00-01',
        qualityResult: '外观、数量、包装检查合格'
      }
      this.inspectOpen = true
    },
    submitInspect() {
      inspectPurchase(this.inspectForm).then(() => {
        this.inspectOpen = false
        this.getList()
        this.$modal.msgSuccess('质检入库成功')
      })
    },
    handleExport() {
      this.download('scm/purchase/export', { ...this.queryParams }, `purchase_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>
