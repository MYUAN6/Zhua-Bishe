<template>
  <div class="app-container">
    <el-form ref="queryForm" :model="queryParams" size="small" :inline="true" v-show="showSearch" label-width="86px">
      <el-form-item label="订单号" prop="salesNo">
        <el-input v-model="queryParams.salesNo" placeholder="请输入订单号" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="客户" prop="customerName">
        <el-input v-model="queryParams.customerName" placeholder="请输入客户名称" clearable @keyup.enter.native="handleQuery" />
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
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['scm:sales:add']">新增订单</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['scm:sales:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['scm:sales:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['scm:sales:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="salesList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="订单号" prop="salesNo" width="170" />
      <el-table-column label="客户" prop="customerName" min-width="130" show-overflow-tooltip />
      <el-table-column label="商品" prop="productName" min-width="170" show-overflow-tooltip />
      <el-table-column label="仓库" prop="warehouseName" min-width="130" show-overflow-tooltip />
      <el-table-column label="下单数" prop="orderQuantity" width="90" align="right" />
      <el-table-column label="锁定" prop="lockedQuantity" width="80" align="right" />
      <el-table-column label="发货" prop="shippedQuantity" width="80" align="right" />
      <el-table-column label="金额" prop="totalAmount" width="110" align="right" />
      <el-table-column label="状态" prop="orderStatus" width="110" align="center">
        <template slot-scope="scope">
          <el-tag :type="statusType(scope.row.orderStatus)" size="mini">{{ statusText(scope.row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="物流单号" prop="logisticsNo" width="130" show-overflow-tooltip />
      <el-table-column label="下单时间" prop="orderTime" width="160" align="center">
        <template slot-scope="scope">{{ parseTime(scope.row.orderTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="250" fixed="right" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button v-if="scope.row.orderStatus === '0'" size="mini" type="text" icon="el-icon-check" @click="handleApprove(scope.row)" v-hasPermi="['scm:sales:audit']">通过</el-button>
          <el-button v-if="scope.row.orderStatus === '0'" size="mini" type="text" icon="el-icon-close" @click="handleReject(scope.row)" v-hasPermi="['scm:sales:audit']">驳回</el-button>
          <el-button v-if="scope.row.orderStatus === '1'" size="mini" type="text" icon="el-icon-lock" @click="handleLock(scope.row)" v-hasPermi="['scm:sales:lock']">锁库</el-button>
          <el-button v-if="scope.row.orderStatus === '3'" size="mini" type="text" icon="el-icon-truck" @click="openShip(scope.row)" v-hasPermi="['scm:sales:ship']">发货</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['scm:sales:edit']">修改</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="720px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="客户名称" prop="customerName">
              <el-input v-model="form.customerName" placeholder="请输入客户名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户电话" prop="customerPhone">
              <el-input v-model="form.customerPhone" placeholder="请输入客户电话" />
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
            <el-form-item label="发货仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" placeholder="请选择仓库" filterable>
                <el-option v-for="item in warehouseOptions" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="下单数量" prop="orderQuantity">
              <el-input-number v-model="form.orderQuantity" :min="1" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="销售单价" prop="salePrice">
              <el-input-number v-model="form.salePrice" :min="0" :precision="2" controls-position="right" />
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

    <el-dialog title="发货登记" :visible.sync="shipOpen" width="520px" append-to-body>
      <el-form ref="shipForm" :model="shipForm" label-width="96px">
        <el-form-item label="发货数量">
          <el-input-number v-model="shipForm.shippedQuantity" :min="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="物流公司">
          <el-input v-model="shipForm.logisticsCompany" placeholder="请输入物流公司" />
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="shipForm.logisticsNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitShip">确 定</el-button>
        <el-button @click="shipOpen = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listSales, getSales, delSales, addSales, updateSales, approveSales, rejectSales, lockSales, shipSales } from '@/api/scm/sales'
import { optionProduct } from '@/api/scm/product'
import { optionWarehouse } from '@/api/scm/warehouse'

export default {
  name: 'ScmSales',
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      salesList: [],
      productOptions: [],
      warehouseOptions: [],
      title: '',
      open: false,
      shipOpen: false,
      shipForm: {},
      statusOptions: [
        { value: '0', label: '待审核', type: 'warning' },
        { value: '1', label: '已通过', type: 'success' },
        { value: '2', label: '已驳回', type: 'danger' },
        { value: '3', label: '已锁库', type: 'primary' },
        { value: '4', label: '已发货', type: 'success' },
        { value: '5', label: '已完成', type: 'success' }
      ],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        salesNo: undefined,
        customerName: undefined,
        orderStatus: undefined
      },
      form: {},
      rules: {
        customerName: [{ required: true, message: '客户名称不能为空', trigger: 'blur' }],
        productId: [{ required: true, message: '商品不能为空', trigger: 'change' }],
        warehouseId: [{ required: true, message: '仓库不能为空', trigger: 'change' }],
        orderQuantity: [{ required: true, message: '下单数量不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.loadOptions()
    this.getList()
  },
  methods: {
    loadOptions() {
      Promise.all([optionProduct(), optionWarehouse()]).then(([products, warehouses]) => {
        this.productOptions = products.data || []
        this.warehouseOptions = warehouses.data || []
      })
    },
    getList() {
      this.loading = true
      listSales(this.queryParams).then(response => {
        this.salesList = response.rows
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
      if (product) this.form.salePrice = Number(product.salePrice || 0)
    },
    reset() {
      this.form = {
        salesId: undefined,
        customerName: undefined,
        customerPhone: undefined,
        productId: undefined,
        warehouseId: undefined,
        orderQuantity: 1,
        salePrice: 0,
        orderStatus: '0',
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
      this.ids = selection.map(item => item.salesId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增销售订单'
    },
    handleUpdate(row) {
      this.reset()
      const salesId = row.salesId || this.ids
      getSales(salesId).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改销售订单'
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        const action = this.form.salesId ? updateSales : addSales
        action(this.form).then(() => {
          this.$modal.msgSuccess(this.form.salesId ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        })
      })
    },
    handleDelete(row) {
      const salesIds = row.salesId || this.ids
      this.$modal.confirm('确认删除销售订单编号为 "' + salesIds + '" 的数据项？').then(() => delSales(salesIds)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleApprove(row) {
      this.$modal.confirm('确认通过销售订单 "' + row.salesNo + '"？').then(() => approveSales(row.salesId)).then(() => {
        this.getList()
        this.$modal.msgSuccess('审核通过')
      }).catch(() => {})
    },
    handleReject(row) {
      this.$modal.confirm('确认驳回销售订单 "' + row.salesNo + '"？').then(() => rejectSales(row.salesId)).then(() => {
        this.getList()
        this.$modal.msgSuccess('已驳回')
      }).catch(() => {})
    },
    handleLock(row) {
      this.$modal.confirm('确认锁定销售订单 "' + row.salesNo + '" 的库存？').then(() => lockSales(row.salesId)).then(() => {
        this.getList()
        this.$modal.msgSuccess('库存锁定成功')
      }).catch(() => {})
    },
    openShip(row) {
      this.shipForm = {
        salesId: row.salesId,
        shippedQuantity: row.lockedQuantity || row.orderQuantity,
        logisticsCompany: row.logisticsCompany,
        logisticsNo: row.logisticsNo
      }
      this.shipOpen = true
    },
    submitShip() {
      shipSales(this.shipForm).then(() => {
        this.shipOpen = false
        this.getList()
        this.$modal.msgSuccess('发货成功')
      })
    },
    handleExport() {
      this.download('scm/sales/export', { ...this.queryParams }, `sales_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>
