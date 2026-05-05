package com.ruoyi.web.controller.scm;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.IScmDashboardService;

/**
 * 供应链驾驶舱
 */
@RestController
@RequestMapping("/scm/dashboard")
public class ScmDashboardController extends BaseController
{
    @Autowired
    private IScmDashboardService dashboardService;

    @GetMapping
    public AjaxResult dashboard()
    {
        return success(dashboardService.getDashboard());
    }
}
