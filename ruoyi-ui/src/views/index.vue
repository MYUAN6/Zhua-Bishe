<template>
  <div class="dashboard-page">
    <section class="dashboard-hero">
      <div>
        <p class="eyebrow">Supply Chain Control Tower</p>
        <h1>电商平台供应链管理系统</h1>
        <p class="subtitle">采购、仓储、订单履约和库存预警集中在同一个工作台。</p>
      </div>
      <div class="hero-actions">
        <el-button type="primary" icon="el-icon-plus" @click="$router.push('/scm/purchase')">采购计划</el-button>
        <el-button icon="el-icon-s-order" @click="$router.push('/scm/sales')">销售订单</el-button>
      </div>
    </section>

    <section class="metric-grid">
      <div v-for="item in metrics" :key="item.key" class="metric-card" :class="item.theme">
        <div class="metric-icon"><i :class="item.icon"></i></div>
        <div>
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </div>
    </section>

    <section class="dashboard-grid">
      <div class="chart-panel wide">
        <div class="panel-head">
          <h2>仓库库存分布</h2>
          <el-button icon="el-icon-refresh" size="mini" circle @click="fetchDashboard" />
        </div>
        <div ref="warehouseChart" class="chart-box"></div>
      </div>

      <div class="chart-panel">
        <div class="panel-head">
          <h2>订单状态结构</h2>
        </div>
        <div ref="statusChart" class="chart-box"></div>
      </div>

      <div class="activity-panel">
        <div class="panel-head">
          <h2>最近履约</h2>
        </div>
        <el-timeline>
          <el-timeline-item v-for="item in recentFulfillment" :key="item.bizNo + item.eventTime" :timestamp="parseTime(item.eventTime)" placement="top">
            <div class="activity-row">
              <el-tag size="mini" :type="item.type === '采购入库' ? 'success' : 'primary'">{{ item.type }}</el-tag>
              <span>{{ item.bizNo }}</span>
              <small>{{ item.stage || '-' }}</small>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>

      <div class="quick-panel">
        <div class="panel-head">
          <h2>业务入口</h2>
        </div>
        <div class="quick-grid">
          <button v-for="item in quickLinks" :key="item.path" type="button" @click="$router.push(item.path)">
            <i :class="item.icon"></i>
            <span>{{ item.label }}</span>
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getDashboard } from '@/api/scm/dashboard'

export default {
  name: 'Index',
  data() {
    return {
      dashboard: {},
      warehouseChart: null,
      statusChart: null,
      quickLinks: [
        { label: '供应商', path: '/scm/supplier', icon: 'el-icon-office-building' },
        { label: '商品SKU', path: '/scm/product', icon: 'el-icon-goods' },
        { label: '仓库库位', path: '/scm/warehouse', icon: 'el-icon-house' },
        { label: '库存盘点', path: '/scm/inventory', icon: 'el-icon-box' }
      ],
      purchaseStatusMap: {
        0: '采购草稿',
        1: '采购待审批',
        2: '采购已通过',
        3: '采购已驳回',
        4: '采购运输中',
        5: '采购已到货',
        6: '采购已入库'
      },
      salesStatusMap: {
        0: '销售待审核',
        1: '销售已通过',
        2: '销售已驳回',
        3: '销售已锁库',
        4: '销售已发货',
        5: '销售已完成'
      }
    }
  },
  computed: {
    metrics() {
      return [
        { key: 'supplier', label: '合作供应商', value: this.dashboard.supplierCount || 0, icon: 'el-icon-office-building', theme: 'teal' },
        { key: 'purchase', label: '待审采购', value: this.dashboard.purchasePendingCount || 0, icon: 'el-icon-document-checked', theme: 'amber' },
        { key: 'sales', label: '待审订单', value: this.dashboard.salesPendingCount || 0, icon: 'el-icon-s-order', theme: 'blue' },
        { key: 'stock', label: '低库存SKU', value: this.dashboard.lowStockCount || 0, icon: 'el-icon-warning-outline', theme: 'red' },
        { key: 'available', label: '可用库存', value: this.dashboard.inventoryAvailableTotal || 0, icon: 'el-icon-box', theme: 'green' },
        { key: 'amount', label: '履约销售额', value: this.formatMoney(this.dashboard.salesAmountTotal), icon: 'el-icon-money', theme: 'violet' }
      ]
    },
    recentFulfillment() {
      return this.dashboard.recentFulfillment || []
    }
  },
  mounted() {
    this.fetchDashboard()
    window.addEventListener('resize', this.resizeCharts)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeCharts)
    if (this.warehouseChart) this.warehouseChart.dispose()
    if (this.statusChart) this.statusChart.dispose()
  },
  methods: {
    fetchDashboard() {
      getDashboard().then(response => {
        this.dashboard = response.data || {}
        this.$nextTick(() => {
          this.renderWarehouseChart()
          this.renderStatusChart()
        })
      })
    },
    formatMoney(value) {
      const number = Number(value || 0)
      return '¥' + number.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })
    },
    resizeCharts() {
      if (this.warehouseChart) this.warehouseChart.resize()
      if (this.statusChart) this.statusChart.resize()
    },
    renderWarehouseChart() {
      if (!this.$refs.warehouseChart) return
      if (!this.warehouseChart) this.warehouseChart = echarts.init(this.$refs.warehouseChart)
      const rows = this.dashboard.inventoryByWarehouse || []
      this.warehouseChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { top: 0, data: ['在库', '锁定'] },
        grid: { left: 32, right: 16, top: 44, bottom: 24, containLabel: true },
        xAxis: { type: 'category', data: rows.map(item => item.name), axisTick: { show: false } },
        yAxis: { type: 'value', splitLine: { lineStyle: { color: '#edf1f7' } } },
        series: [
          { name: '在库', type: 'bar', barMaxWidth: 34, data: rows.map(item => item.quantity), itemStyle: { color: '#2f80ed', borderRadius: [4, 4, 0, 0] } },
          { name: '锁定', type: 'bar', barMaxWidth: 34, data: rows.map(item => item.lockedQuantity), itemStyle: { color: '#f2994a', borderRadius: [4, 4, 0, 0] } }
        ]
      })
    },
    renderStatusChart() {
      if (!this.$refs.statusChart) return
      if (!this.statusChart) this.statusChart = echarts.init(this.$refs.statusChart)
      const rows = this.dashboard.orderStatusCount || []
      const data = rows.map(item => {
        const label = item.type === '采购' ? this.purchaseStatusMap[item.status] : this.salesStatusMap[item.status]
        return { name: label || (item.type + item.status), value: item.value }
      })
      this.statusChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: 0, type: 'scroll' },
        color: ['#2f80ed', '#27ae60', '#f2994a', '#eb5757', '#9b51e0', '#56ccf2', '#6fcf97'],
        series: [{
          type: 'pie',
          radius: ['42%', '68%'],
          center: ['50%', '42%'],
          avoidLabelOverlap: true,
          label: { formatter: '{b}' },
          data
        }]
      })
    }
  }
}
</script>

<style scoped lang="scss">
.dashboard-page {
  min-height: calc(100vh - 84px);
  padding: 22px;
  background: #f5f7fb;
  color: #1f2d3d;
}

.dashboard-hero {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: center;
  padding: 24px 26px;
  background: linear-gradient(135deg, #12343b 0%, #24535f 46%, #5f6f52 100%);
  border-radius: 8px;
  color: #fff;
}

.eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0;
  opacity: .78;
}

h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 0;
}

.subtitle {
  margin: 10px 0 0;
  color: rgba(255, 255, 255, .82);
}

.hero-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(150px, 1fr));
  gap: 14px;
  margin: 16px 0;
}

.metric-card {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 86px;
  padding: 16px;
  background: #fff;
  border: 1px solid #e7ebf3;
  border-radius: 8px;
}

.metric-card span {
  display: block;
  color: #7b8794;
  font-size: 13px;
}

.metric-card strong {
  display: block;
  margin-top: 6px;
  font-size: 24px;
  line-height: 1;
}

.metric-icon {
  width: 38px;
  height: 38px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: #fff;
}

.teal .metric-icon { background: #0f8b8d; }
.amber .metric-icon { background: #f2994a; }
.blue .metric-icon { background: #2f80ed; }
.red .metric-icon { background: #eb5757; }
.green .metric-icon { background: #27ae60; }
.violet .metric-icon { background: #9b51e0; }

.dashboard-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
}

.chart-panel,
.activity-panel,
.quick-panel {
  min-width: 0;
  background: #fff;
  border: 1px solid #e7ebf3;
  border-radius: 8px;
  padding: 18px;
}

.wide {
  grid-column: span 1;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.panel-head h2 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
}

.chart-box {
  height: 310px;
}

.activity-panel {
  grid-column: span 1;
}

.activity-row {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.activity-row small {
  color: #7b8794;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.quick-grid button {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 54px;
  padding: 0 14px;
  border: 1px solid #e1e7f0;
  border-radius: 8px;
  background: #fbfcff;
  color: #1f2d3d;
  cursor: pointer;
}

.quick-grid button:hover {
  border-color: #2f80ed;
  color: #2f80ed;
}

@media (max-width: 1200px) {
  .metric-grid {
    grid-template-columns: repeat(3, minmax(150px, 1fr));
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .dashboard-page {
    padding: 12px;
  }

  .dashboard-hero {
    align-items: flex-start;
    flex-direction: column;
  }

  .metric-grid,
  .quick-grid {
    grid-template-columns: 1fr;
  }

  h1 {
    font-size: 22px;
  }
}
</style>
