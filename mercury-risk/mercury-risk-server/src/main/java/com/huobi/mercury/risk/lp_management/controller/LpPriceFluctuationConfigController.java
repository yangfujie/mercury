package com.huobi.mercury.risk.lp_management.controller;


import com.google.common.base.Preconditions;
import com.huobi.mercury.risk.infrastructure.common.CommonResult;
import com.huobi.mercury.risk.lp_management.common.adapter.LpPriceFluctuationConfigAdapter;
import com.huobi.mercury.risk.lp_management.entity.LpPriceFluctuationConfig;
import com.huobi.mercury.risk.lp_management.model.LpConfigModel;
import com.huobi.mercury.risk.lp_management.service.LpPriceFluctuationConfigService;
import com.huobi.mercury.risk.lp_management.vo.LpPriceFluctuationConfigVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

/**
 * lp明细controller
 */
@RestController
@Slf4j
@RequestMapping("/api/lp_price_fluctuation_config")
@Api(tags = "自动拆除lp配置")
public class LpPriceFluctuationConfigController {

    @Autowired
    private LpPriceFluctuationConfigService lpPriceFluctuationConfigService;

    @PostMapping("/save_config")
    @ApiOperation(value = "保存配置")
    public CommonResult<Long> saveConfig(@RequestBody LpConfigModel model) {
        Preconditions.checkArgument(StringUtils.isNotEmpty(model.getLpName()),"lpName不能为空");
        Preconditions.checkArgument(Objects.nonNull(model.getPriceDownRatio()),"价格下降不能为空");
        Preconditions.checkArgument(Objects.nonNull(model.getPriceUpRatio()),"价格上涨不能为空");
        Preconditions.checkArgument(Objects.nonNull(model.getRemoveRatio()),"拆除比例不能为空");
        Preconditions.checkArgument(Objects.nonNull(model.getOnOff()),"开关不能为空");
        Long id = lpPriceFluctuationConfigService.saveConfig(model);
        return CommonResult.success(id);
    }

    @PostMapping("/update_config")
    @ApiOperation(value = "修改配置")
    public CommonResult<Long> updateConfig(@RequestBody LpConfigModel model) {
        Preconditions.checkArgument(Objects.nonNull(model.getId()),"id不能为空");
        Preconditions.checkArgument(StringUtils.isNotEmpty(model.getLpName()),"lpName不能为空");
        Preconditions.checkArgument(Objects.nonNull(model.getPriceDownRatio()),"价格下降不能为空");
        Preconditions.checkArgument(Objects.nonNull(model.getPriceUpRatio()),"价格上涨不能为空");
        Preconditions.checkArgument(Objects.nonNull(model.getRemoveRatio()),"拆除比例不能为空");
        Preconditions.checkArgument(Objects.nonNull(model.getOnOff()),"开关不能为空");
        Long id = lpPriceFluctuationConfigService.updateConfig(model);
        return CommonResult.success(id);
    }

    @GetMapping("/get_config_by_name")
    @ApiOperation(value = "根据lp名称查询配置")
    public CommonResult<LpPriceFluctuationConfigVo> getConfigByName(@RequestParam("lpName") String lpName) {
        Preconditions.checkArgument(StringUtils.isNotEmpty(lpName),"lpName不能为空");
        LpPriceFluctuationConfig config = lpPriceFluctuationConfigService.getConfigByName(lpName);
        return CommonResult.success(LpPriceFluctuationConfigAdapter.adapterLpPriceFluctuationConfigVo(config));
    }

}
