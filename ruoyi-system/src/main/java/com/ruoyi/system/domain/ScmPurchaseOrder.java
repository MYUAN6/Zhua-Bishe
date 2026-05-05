package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 采购单对象 scm_purchase_order
 */
public class ScmPurchaseOrder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 采购ID */
    private Long purchaseId;

    /** 采购单号 */
    @Excel(name = "采购单号")
    private String purchaseNo;

    /** 供应商ID */
    private Long supplierId;

    /** 商品ID */
    private Long productId;

    /** 仓库ID */
    private Long warehouseId;

    /** 采购数量 */
    @Excel(name = "采购数量")
    private Integer purchaseQuantity;

    /** 实收数量 */
    @Excel(name = "实收数量")
    private Integer receivedQuantity;

    /** 合格数量 */
    @Excel(name = "合格数量")
    private Integer qualifiedQuantity;

    /** 单价 */
    @Excel(name = "单价")
    private BigDecimal unitPrice;

    /** 总金额 */
    @Excel(name = "总金额")
    private BigDecimal totalAmount;

    /** 状态（0草稿 1待审批 2已通过 3已驳回 4运输中 5已到货 6已质检入库） */
    @Excel(name = "状态", readConverterExp = "0=草稿,1=待审批,2=已通过,3=已驳回,4=运输中,5=已到货,6=已质检入库")
    private String orderStatus;

    /** 物流公司 */
    @Excel(name = "物流公司")
    private String logisticsCompany;

    /** 物流单号 */
    @Excel(name = "物流单号")
    private String logisticsNo;

    /** 质检结果 */
    @Excel(name = "质检结果")
    private String qualityResult;

    /** 入库库位 */
    @Excel(name = "入库库位")
    private String locationCode;

    /** 计划到货日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "计划到货日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date plannedArrivalDate;

    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

    /** 审批人 */
    @Excel(name = "审批人")
    private String auditBy;

    /** 审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;

    /** 供应商名称 */
    @Excel(name = "供应商名称")
    private String supplierName;

    /** SKU编码 */
    @Excel(name = "SKU编码")
    private String skuCode;

    /** 商品名称 */
    @Excel(name = "商品名称")
    private String productName;

    /** 仓库名称 */
    @Excel(name = "仓库名称")
    private String warehouseName;

    public Long getPurchaseId()
    {
        return purchaseId;
    }

    public void setPurchaseId(Long purchaseId)
    {
        this.purchaseId = purchaseId;
    }

    public String getPurchaseNo()
    {
        return purchaseNo;
    }

    public void setPurchaseNo(String purchaseNo)
    {
        this.purchaseNo = purchaseNo;
    }

    public Long getSupplierId()
    {
        return supplierId;
    }

    public void setSupplierId(Long supplierId)
    {
        this.supplierId = supplierId;
    }

    public Long getProductId()
    {
        return productId;
    }

    public void setProductId(Long productId)
    {
        this.productId = productId;
    }

    public Long getWarehouseId()
    {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId)
    {
        this.warehouseId = warehouseId;
    }

    public Integer getPurchaseQuantity()
    {
        return purchaseQuantity;
    }

    public void setPurchaseQuantity(Integer purchaseQuantity)
    {
        this.purchaseQuantity = purchaseQuantity;
    }

    public Integer getReceivedQuantity()
    {
        return receivedQuantity;
    }

    public void setReceivedQuantity(Integer receivedQuantity)
    {
        this.receivedQuantity = receivedQuantity;
    }

    public Integer getQualifiedQuantity()
    {
        return qualifiedQuantity;
    }

    public void setQualifiedQuantity(Integer qualifiedQuantity)
    {
        this.qualifiedQuantity = qualifiedQuantity;
    }

    public BigDecimal getUnitPrice()
    {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice)
    {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalAmount()
    {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public String getOrderStatus()
    {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus)
    {
        this.orderStatus = orderStatus;
    }

    public String getLogisticsCompany()
    {
        return logisticsCompany;
    }

    public void setLogisticsCompany(String logisticsCompany)
    {
        this.logisticsCompany = logisticsCompany;
    }

    public String getLogisticsNo()
    {
        return logisticsNo;
    }

    public void setLogisticsNo(String logisticsNo)
    {
        this.logisticsNo = logisticsNo;
    }

    public String getQualityResult()
    {
        return qualityResult;
    }

    public void setQualityResult(String qualityResult)
    {
        this.qualityResult = qualityResult;
    }

    public String getLocationCode()
    {
        return locationCode;
    }

    public void setLocationCode(String locationCode)
    {
        this.locationCode = locationCode;
    }

    public Date getPlannedArrivalDate()
    {
        return plannedArrivalDate;
    }

    public void setPlannedArrivalDate(Date plannedArrivalDate)
    {
        this.plannedArrivalDate = plannedArrivalDate;
    }

    public Date getSubmitTime()
    {
        return submitTime;
    }

    public void setSubmitTime(Date submitTime)
    {
        this.submitTime = submitTime;
    }

    public String getAuditBy()
    {
        return auditBy;
    }

    public void setAuditBy(String auditBy)
    {
        this.auditBy = auditBy;
    }

    public Date getAuditTime()
    {
        return auditTime;
    }

    public void setAuditTime(Date auditTime)
    {
        this.auditTime = auditTime;
    }

    public String getSupplierName()
    {
        return supplierName;
    }

    public void setSupplierName(String supplierName)
    {
        this.supplierName = supplierName;
    }

    public String getSkuCode()
    {
        return skuCode;
    }

    public void setSkuCode(String skuCode)
    {
        this.skuCode = skuCode;
    }

    public String getProductName()
    {
        return productName;
    }

    public void setProductName(String productName)
    {
        this.productName = productName;
    }

    public String getWarehouseName()
    {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName)
    {
        this.warehouseName = warehouseName;
    }
}
