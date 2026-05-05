<template>
  <div class="app-container scm-inventory">
    <el-form ref="queryForm" :model="queryParams" size="small" :inline="true" v-show="showSearch" label-width="86px">
      <el-form-item label="商品名称" prop="productName">
        <el-input v-model="queryParams.productName" placeholder="请输入商品名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="仓库" prop="warehouseId">
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库" clearable filterable>
          <el-option v-for="item in warehouseOptions" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" />
        </el-select>
      </el-form-item>
      <el-form-item label="低库存" prop="onlyLowStock">
        <el-switch v-model="queryParams.onlyLowStock" active-text="只看预警" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['scm:inventory:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['scm:inventory:edit']">盘点调整</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['scm:inventory:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['scm:inventory:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="inventoryList" @selection-change="handleSelectionChange" row-key="inventoryId">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="SKU" prop="skuCode" width="140" />
      <el-table-column label="商品名称" prop="productName" min-width="180" show-overflow-tooltip />
      <el-table-column label="仓库" prop="warehouseName" min-width="150" show-overflow-tooltip />
      <el-table-column label="库位" prop="locationCode" width="110" align="center" />
      <el-table-column label="在库" prop="quantity" width="90" align="right" />
      <el-table-column label="锁定" prop="lockedQuantity" width="90" align="right" />
      <el-table-column label="可用" prop="availableQuantity" width="90" align="right">
        <template slot-scope="scope">
          <span :class="{ danger: isLowStock(scope.row) }">{{ scope.row.availableQuantity }}</span>
        </template>
      </el-table-column>
      <el-table-column label="安全库存" prop="safetyStock" width="100" align="right" />
      <el-table-column label="预警" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="isLowStock(scope.row)" type="danger" size="mini">低库存</el-tag>
          <el-tag v-else type="success" size="mini">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" width="90" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'warning'" size="mini">{{ scope.row.status === '0' ? '正常' : '冻结' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="120" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['scm:inventory:edit']">盘点</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="620px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="92px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="商品" prop="productId">
              <el-select v-model="form.productId" placeholder="请选择商品" filterable>
                <el-option v-for="item in productOptions" :key="item.productId" :label="item.skuCode + ' / ' + item.productName" :value="item.productId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" placeholder="请选择仓库" filterable>
                <el-option v-for="item in warehouseOptions" :key="item.warehouseId" :label="item.warehouseName" :value="item.warehouseId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库位" prop="locationCode">
              <el-input v-model="form.locationCode" placeholder="请输入库位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-switch v-model="form.status" active-value="0" inactive-value="1" active-text="正常" inactive-text="冻结" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="在库数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="0" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="锁定数量" prop="lockedQuantity">
              <el-input-number v-model="form.lockedQuantity" :min="0" controls-position="right" />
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
import { listInventory, getInventory, delInventory, addInventory, updateInventory } from '@/api/scm/inventory'
import { optionProduct } from '@/api/scm/product'
import { optionWarehouse } from '@/api/scm/warehouse'

export default {
  name: 'ScmInventory',
  data() {
    return {
      loading: true,
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,
      total: 0,
      inventoryList: [],
      productOptions: [],
      warehouseOptions: [],
      title: '',
      open: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        productName: undefined,
        warehouseId: undefined,
        onlyLowStock: false
      },
      form: {},
      rules: {
        productId: [{ required: true, message: '商品不能为空', trigger: 'change' }],
        warehouseId: [{ required: true, message: '仓库不能为空', trigger: 'change' }],
        quantity: [{ required: true, message: '在库数量不能为空', trigger: 'blur' }]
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
      listInventory(this.queryParams).then(response => {
        this.inventoryList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    isLowStock(row) {
      return Number(row.availableQuantity || 0) <= Number(row.safetyStock || 0)
    },
    reset() {
      this.form = {
        inventoryId: undefined,
        productId: undefined,
        warehouseId: undefined,
        locationCode: 'A-00-01',
        quantity: 0,
        lockedQuantity: 0,
        status: '0',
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
      this.queryParams.onlyLowStock = false
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.inventoryId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增库存'
    },
    handleUpdate(row) {
      this.reset()
      const inventoryId = row.inventoryId || this.ids
      getInventory(inventoryId).then(response => {
        this.form = response.data
        this.open = true
        this.title = '库存盘点调整'
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        const action = this.form.inventoryId ? updateInventory : addInventory
        action(this.form).then(() => {
          this.$modal.msgSuccess(this.form.inventoryId ? '调整成功' : '新增成功')
          this.open = false
          this.getList()
        })
      })
    },
    handleDelete(row) {
      const inventoryIds = row.inventoryId || this.ids
      this.$modal.confirm('确认删除库存编号为 "' + inventoryIds + '" 的数据项？').then(() => {
        return delInventory(inventoryIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('scm/inventory/export', { ...this.queryParams }, `inventory_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>

<style scoped lang="scss">
.scm-inventory {
  .danger {
    color: #c0392b;
    font-weight: 600;
  }
}
</style>
