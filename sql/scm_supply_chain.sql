-- ----------------------------
-- 电商平台供应链管理系统业务表与菜单初始化
-- 执行方式：先导入若依基础脚本，再导入本脚本。
-- ----------------------------

create table if not exists scm_supplier (
  supplier_id             bigint(20)      not null auto_increment    comment '供应商ID',
  supplier_code           varchar(64)     not null                   comment '供应商编码',
  supplier_name           varchar(120)    not null                   comment '供应商名称',
  category                varchar(50)     default ''                 comment '供应商类别',
  contact_name            varchar(50)     default ''                 comment '联系人',
  contact_phone           varchar(30)     default ''                 comment '联系电话',
  email                   varchar(100)    default ''                 comment '邮箱',
  rating                  decimal(3,1)    default 4.0                comment '供应商评级',
  status                  char(1)         default '0'                comment '状态（0合作中 1停用 2观察）',
  address                 varchar(255)    default ''                 comment '地址',
  contract_no             varchar(80)     default ''                 comment '合同编号',
  contract_start_date     date                                       comment '合同开始日期',
  contract_end_date       date                                       comment '合同结束日期',
  cooperation_count       int(11)         default 0                  comment '合作次数',
  last_cooperation_time   datetime                                  comment '最近合作时间',
  create_by               varchar(64)     default ''                 comment '创建者',
  create_time             datetime                                  comment '创建时间',
  update_by               varchar(64)     default ''                 comment '更新者',
  update_time             datetime                                  comment '更新时间',
  remark                  varchar(500)    default ''                 comment '备注',
  primary key (supplier_id),
  unique key uk_supplier_code (supplier_code)
) engine=innodb auto_increment=100 comment='供应商表';

create table if not exists scm_warehouse (
  warehouse_id            bigint(20)      not null auto_increment    comment '仓库ID',
  warehouse_code          varchar(64)     not null                   comment '仓库编码',
  warehouse_name          varchar(120)    not null                   comment '仓库名称',
  keeper                  varchar(50)     default ''                 comment '负责人',
  phone                   varchar(30)     default ''                 comment '联系电话',
  capacity                int(11)         default 0                  comment '容量',
  status                  char(1)         default '0'                comment '状态（0启用 1停用）',
  address                 varchar(255)    default ''                 comment '地址',
  create_by               varchar(64)     default ''                 comment '创建者',
  create_time             datetime                                  comment '创建时间',
  update_by               varchar(64)     default ''                 comment '更新者',
  update_time             datetime                                  comment '更新时间',
  remark                  varchar(500)    default ''                 comment '备注',
  primary key (warehouse_id),
  unique key uk_warehouse_code (warehouse_code)
) engine=innodb auto_increment=100 comment='仓库表';

create table if not exists scm_product (
  product_id              bigint(20)      not null auto_increment    comment '商品ID',
  sku_code                varchar(64)     not null                   comment 'SKU编码',
  product_name            varchar(120)    not null                   comment '商品名称',
  category                varchar(50)     default ''                 comment '商品类目',
  specification           varchar(120)    default ''                 comment '规格',
  unit                    varchar(20)     default '件'               comment '计量单位',
  purchase_price          decimal(12,2)   default 0.00               comment '采购价',
  sale_price              decimal(12,2)   default 0.00               comment '销售价',
  safety_stock            int(11)         default 0                  comment '安全库存',
  status                  char(1)         default '0'                comment '状态（0上架 1下架）',
  create_by               varchar(64)     default ''                 comment '创建者',
  create_time             datetime                                  comment '创建时间',
  update_by               varchar(64)     default ''                 comment '更新者',
  update_time             datetime                                  comment '更新时间',
  remark                  varchar(500)    default ''                 comment '备注',
  primary key (product_id),
  unique key uk_sku_code (sku_code)
) engine=innodb auto_increment=100 comment='商品SKU表';

create table if not exists scm_inventory (
  inventory_id            bigint(20)      not null auto_increment    comment '库存ID',
  product_id              bigint(20)      not null                   comment '商品ID',
  warehouse_id            bigint(20)      not null                   comment '仓库ID',
  location_code           varchar(64)     default ''                 comment '库位编码',
  quantity                int(11)         default 0                  comment '在库数量',
  locked_quantity         int(11)         default 0                  comment '锁定数量',
  status                  char(1)         default '0'                comment '状态（0正常 1冻结）',
  create_by               varchar(64)     default ''                 comment '创建者',
  create_time             datetime                                  comment '创建时间',
  update_by               varchar(64)     default ''                 comment '更新者',
  update_time             datetime                                  comment '更新时间',
  remark                  varchar(500)    default ''                 comment '备注',
  primary key (inventory_id),
  unique key uk_product_warehouse (product_id, warehouse_id)
) engine=innodb auto_increment=100 comment='库存表';

create table if not exists scm_purchase_order (
  purchase_id             bigint(20)      not null auto_increment    comment '采购ID',
  purchase_no             varchar(64)     not null                   comment '采购单号',
  supplier_id             bigint(20)      not null                   comment '供应商ID',
  product_id              bigint(20)      not null                   comment '商品ID',
  warehouse_id            bigint(20)      not null                   comment '仓库ID',
  purchase_quantity       int(11)         default 0                  comment '采购数量',
  received_quantity       int(11)         default 0                  comment '实收数量',
  qualified_quantity      int(11)         default 0                  comment '合格数量',
  unit_price              decimal(12,2)   default 0.00               comment '单价',
  total_amount            decimal(12,2)   default 0.00               comment '总金额',
  order_status            char(1)         default '0'                comment '状态（0草稿 1待审批 2已通过 3已驳回 4运输中 5已到货 6已质检入库）',
  logistics_company       varchar(80)     default ''                 comment '物流公司',
  logistics_no            varchar(80)     default ''                 comment '物流单号',
  quality_result          varchar(255)    default ''                 comment '质检结果',
  location_code           varchar(64)     default ''                 comment '入库库位',
  planned_arrival_date    date                                       comment '计划到货日期',
  submit_time             datetime                                  comment '提交时间',
  audit_by                varchar(64)     default ''                 comment '审批人',
  audit_time              datetime                                  comment '审批时间',
  create_by               varchar(64)     default ''                 comment '创建者',
  create_time             datetime                                  comment '创建时间',
  update_by               varchar(64)     default ''                 comment '更新者',
  update_time             datetime                                  comment '更新时间',
  remark                  varchar(500)    default ''                 comment '备注',
  primary key (purchase_id),
  unique key uk_purchase_no (purchase_no),
  key idx_purchase_status (order_status)
) engine=innodb auto_increment=100 comment='采购单表';

create table if not exists scm_sales_order (
  sales_id                bigint(20)      not null auto_increment    comment '销售订单ID',
  sales_no                varchar(64)     not null                   comment '销售订单号',
  customer_name           varchar(120)    not null                   comment '客户名称',
  customer_phone          varchar(30)     default ''                 comment '客户电话',
  product_id              bigint(20)      not null                   comment '商品ID',
  warehouse_id            bigint(20)      not null                   comment '仓库ID',
  order_quantity          int(11)         default 0                  comment '下单数量',
  locked_quantity         int(11)         default 0                  comment '锁定数量',
  shipped_quantity        int(11)         default 0                  comment '发货数量',
  sale_price              decimal(12,2)   default 0.00               comment '销售价',
  total_amount            decimal(12,2)   default 0.00               comment '总金额',
  order_status            char(1)         default '0'                comment '状态（0待审核 1已通过 2已驳回 3已锁库 4已发货 5已完成）',
  logistics_company       varchar(80)     default ''                 comment '物流公司',
  logistics_no            varchar(80)     default ''                 comment '物流单号',
  order_time              datetime                                  comment '下单时间',
  audit_by                varchar(64)     default ''                 comment '审批人',
  audit_time              datetime                                  comment '审批时间',
  ship_time               datetime                                  comment '发货时间',
  create_by               varchar(64)     default ''                 comment '创建者',
  create_time             datetime                                  comment '创建时间',
  update_by               varchar(64)     default ''                 comment '更新者',
  update_time             datetime                                  comment '更新时间',
  remark                  varchar(500)    default ''                 comment '备注',
  primary key (sales_id),
  unique key uk_sales_no (sales_no),
  key idx_sales_status (order_status)
) engine=innodb auto_increment=100 comment='销售订单表';

-- ----------------------------
-- 演示数据
-- ----------------------------
insert ignore into scm_supplier(supplier_id, supplier_code, supplier_name, category, contact_name, contact_phone, email, rating, status, address, contract_no, contract_start_date, contract_end_date, cooperation_count, last_cooperation_time, create_by, create_time, remark) values
(1, 'SUP-001', '杭州云仓数码科技有限公司', '品牌商', '周明', '13800010001', 'supply01@example.com', 4.7, '0', '浙江省杭州市余杭区仓前街道', 'HT-SUP-2026-001', '2026-01-01', '2026-12-31', 12, sysdate(), 'admin', sysdate(), '核心数码品类供应商'),
(2, 'SUP-002', '广州优选生活用品有限公司', '生产商', '梁倩', '13800010002', 'supply02@example.com', 4.3, '0', '广东省广州市白云区', 'HT-SUP-2026-002', '2026-01-01', '2026-12-31', 8, sysdate(), 'admin', sysdate(), '日用品稳定供货'),
(3, 'SUP-003', '上海快达物流服务有限公司', '物流服务商', '秦涛', '13800010003', 'logistics@example.com', 4.1, '2', '上海市青浦区', 'HT-LOG-2026-001', '2026-01-15', '2026-12-31', 6, sysdate(), 'admin', sysdate(), '旺季时效需跟踪');

insert ignore into scm_warehouse(warehouse_id, warehouse_code, warehouse_name, keeper, phone, capacity, status, address, create_by, create_time, remark) values
(1, 'WH-HZ-01', '杭州主仓', '李敏', '13900020001', 50000, '0', '杭州市临平区智能仓储园', 'admin', sysdate(), '华东主力仓'),
(2, 'WH-GZ-01', '广州南区仓', '陈峰', '13900020002', 32000, '0', '广州市花都区电商物流园', 'admin', sysdate(), '华南履约仓'),
(3, 'WH-CD-01', '成都西区仓', '赵宁', '13900020003', 26000, '0', '成都市双流区航空港', 'admin', sysdate(), '西南区域仓');

insert ignore into scm_product(product_id, sku_code, product_name, category, specification, unit, purchase_price, sale_price, safety_stock, status, create_by, create_time, remark) values
(1, 'SKU-10001', '蓝牙降噪耳机', '数码', '黑色/标准版', '件', 129.00, 219.00, 80, '0', 'admin', sysdate(), '高周转SKU'),
(2, 'SKU-20001', '纯棉四件套', '家居', '1.8m床/浅灰', '套', 148.00, 269.00, 60, '0', 'admin', sysdate(), '家居热销品'),
(3, 'SKU-30001', '便携保温杯', '日用', '500ml/白色', '件', 32.00, 69.00, 120, '0', 'admin', sysdate(), '日用补货品'),
(4, 'SKU-40001', '维C咀嚼片', '食品', '60片/瓶', '瓶', 18.00, 39.00, 100, '0', 'admin', sysdate(), '保健食品');

insert ignore into scm_inventory(inventory_id, product_id, warehouse_id, location_code, quantity, locked_quantity, status, create_by, create_time, remark) values
(1, 1, 1, 'A-01-01', 520, 36, '0', 'admin', sysdate(), ''),
(2, 2, 1, 'B-02-06', 180, 20, '0', 'admin', sysdate(), ''),
(3, 3, 2, 'C-03-02', 96, 10, '0', 'admin', sysdate(), '接近安全库存'),
(4, 4, 3, 'D-01-04', 72, 8, '0', 'admin', sysdate(), '低库存关注');

insert ignore into scm_purchase_order(purchase_id, purchase_no, supplier_id, product_id, warehouse_id, purchase_quantity, received_quantity, qualified_quantity, unit_price, total_amount, order_status, logistics_company, logistics_no, quality_result, location_code, planned_arrival_date, submit_time, audit_by, audit_time, create_by, create_time, update_by, update_time, remark) values
(1, 'PO202605010001', 1, 1, 1, 200, 200, 198, 129.00, 25800.00, '6', '顺丰供应链', 'SF202605010001', '抽检合格，2件外箱轻微破损已剔除', 'A-01-02', '2026-05-03', '2026-05-01 09:10:00', 'admin', '2026-05-01 10:20:00', 'admin', '2026-05-01 09:00:00', 'admin', sysdate(), '已完成入库'),
(2, 'PO202605020001', 2, 3, 2, 300, 0, 0, 32.00, 9600.00, '1', '', '', '', '', '2026-05-08', '2026-05-02 14:00:00', '', null, 'admin', '2026-05-02 13:50:00', '', null, '等待采购经理审批');

insert ignore into scm_sales_order(sales_id, sales_no, customer_name, customer_phone, product_id, warehouse_id, order_quantity, locked_quantity, shipped_quantity, sale_price, total_amount, order_status, logistics_company, logistics_no, order_time, audit_by, audit_time, ship_time, create_by, create_time, update_by, update_time, remark) values
(1, 'SO202605030001', '星云数码旗舰店', '13700030001', 1, 1, 36, 0, 36, 219.00, 7884.00, '4', '顺丰速运', 'SF880012345', '2026-05-03 11:20:00', 'admin', '2026-05-03 11:30:00', '2026-05-03 15:40:00', 'admin', '2026-05-03 11:20:00', 'admin', sysdate(), '已发货'),
(2, 'SO202605040001', '优选生活馆', '13700030002', 2, 1, 20, 20, 0, 269.00, 5380.00, '3', '', '', '2026-05-04 10:08:00', 'admin', '2026-05-04 10:20:00', null, 'admin', '2026-05-04 10:08:00', 'admin', sysdate(), '等待发货'),
(3, 'SO202605040002', '华南团购客户', '13700030003', 3, 2, 40, 0, 0, 69.00, 2760.00, '0', '', '', '2026-05-04 15:18:00', '', null, null, 'admin', '2026-05-04 15:18:00', '', null, '待审核');

-- ----------------------------
-- 菜单与权限
-- ----------------------------
insert ignore into sys_menu values('2000', '供应链管理', '0', '4', 'scm', null, '', 'Scm', 1, 0, 'M', '0', '0', '', 'shopping', 'admin', sysdate(), '', null, '供应链管理目录');
insert ignore into sys_menu values('2001', '供应商管理', '2000', '1', 'supplier', 'scm/supplier/index', '', 'ScmSupplier', 1, 0, 'C', '0', '0', 'scm:supplier:list', 'peoples', 'admin', sysdate(), '', null, '供应商管理菜单');
insert ignore into sys_menu values('2002', '商品SKU管理', '2000', '2', 'product', 'scm/product/index', '', 'ScmProduct', 1, 0, 'C', '0', '0', 'scm:product:list', 'shopping', 'admin', sysdate(), '', null, '商品SKU管理菜单');
insert ignore into sys_menu values('2003', '仓库管理', '2000', '3', 'warehouse', 'scm/warehouse/index', '', 'ScmWarehouse', 1, 0, 'C', '0', '0', 'scm:warehouse:list', 'nested', 'admin', sysdate(), '', null, '仓库管理菜单');
insert ignore into sys_menu values('2004', '库存管理', '2000', '4', 'inventory', 'scm/inventory/index', '', 'ScmInventory', 1, 0, 'C', '0', '0', 'scm:inventory:list', 'tree-table', 'admin', sysdate(), '', null, '库存管理菜单');
insert ignore into sys_menu values('2005', '采购管理', '2000', '5', 'purchase', 'scm/purchase/index', '', 'ScmPurchase', 1, 0, 'C', '0', '0', 'scm:purchase:list', 'form', 'admin', sysdate(), '', null, '采购管理菜单');
insert ignore into sys_menu values('2006', '销售订单', '2000', '6', 'sales', 'scm/sales/index', '', 'ScmSales', 1, 0, 'C', '0', '0', 'scm:sales:list', 'list', 'admin', sysdate(), '', null, '销售订单菜单');

insert ignore into sys_menu values('2100', '供应商查询', '2001', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:supplier:query', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2101', '供应商新增', '2001', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:supplier:add', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2102', '供应商修改', '2001', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:supplier:edit', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2103', '供应商删除', '2001', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:supplier:remove', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2104', '供应商导出', '2001', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:supplier:export', '#', 'admin', sysdate(), '', null, '');

insert ignore into sys_menu values('2110', '商品查询', '2002', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:product:query', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2111', '商品新增', '2002', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:product:add', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2112', '商品修改', '2002', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:product:edit', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2113', '商品删除', '2002', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:product:remove', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2114', '商品导出', '2002', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:product:export', '#', 'admin', sysdate(), '', null, '');

insert ignore into sys_menu values('2120', '仓库查询', '2003', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:warehouse:query', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2121', '仓库新增', '2003', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:warehouse:add', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2122', '仓库修改', '2003', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:warehouse:edit', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2123', '仓库删除', '2003', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:warehouse:remove', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2124', '仓库导出', '2003', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:warehouse:export', '#', 'admin', sysdate(), '', null, '');

insert ignore into sys_menu values('2130', '库存查询', '2004', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:inventory:query', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2131', '库存新增', '2004', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:inventory:add', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2132', '库存修改', '2004', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:inventory:edit', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2133', '库存删除', '2004', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:inventory:remove', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2134', '库存导出', '2004', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:inventory:export', '#', 'admin', sysdate(), '', null, '');

insert ignore into sys_menu values('2140', '采购查询', '2005', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:purchase:query', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2141', '采购新增', '2005', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:purchase:add', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2142', '采购修改', '2005', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:purchase:edit', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2143', '采购删除', '2005', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:purchase:remove', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2144', '采购导出', '2005', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:purchase:export', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2145', '采购提交', '2005', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:purchase:submit', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2146', '采购审批', '2005', '7', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:purchase:approve', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2147', '到货登记', '2005', '8', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:purchase:receive', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2148', '质检入库', '2005', '9', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:purchase:inspect', '#', 'admin', sysdate(), '', null, '');

insert ignore into sys_menu values('2150', '销售查询', '2006', '1', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:sales:query', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2151', '销售新增', '2006', '2', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:sales:add', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2152', '销售修改', '2006', '3', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:sales:edit', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2153', '销售删除', '2006', '4', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:sales:remove', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2154', '销售导出', '2006', '5', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:sales:export', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2155', '销售审核', '2006', '6', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:sales:audit', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2156', '库存锁定', '2006', '7', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:sales:lock', '#', 'admin', sysdate(), '', null, '');
insert ignore into sys_menu values('2157', '订单发货', '2006', '8', '#', '', '', '', 1, 0, 'F', '0', '0', 'scm:sales:ship', '#', 'admin', sysdate(), '', null, '');
