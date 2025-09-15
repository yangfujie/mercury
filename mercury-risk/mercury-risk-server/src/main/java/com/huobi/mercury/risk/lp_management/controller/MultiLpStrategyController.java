package com.huobi.mercury.risk.lp_management.controller;


import com.huobi.mercury.risk.infrastructure.common.CommonResult;
import com.huobi.mercury.risk.lp_management.entity.MultiLpInfo;
import com.huobi.mercury.risk.lp_management.enums.LpWithdrawTypeEnum;
import com.huobi.mercury.risk.lp_management.model.MultiLpStrategyReq;
import com.huobi.mercury.risk.lp_management.service.MultiLpInfoService;
import com.huobi.mercury.risk.lp_management.service.MultiLpStrategyService;
import com.huobi.mercury.risk.lp_management.vo.DictVo;
import com.huobi.mercury.risk.lp_management.vo.MultiLpStrategyVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


/**
 * 多币风控策略controller
 */
@RestController
@Slf4j
@RequestMapping("/api/multi_lp_strategy")
@Api(tags = "多币风控策略controller")
public class MultiLpStrategyController {

    @Resource
    private MultiLpInfoService multiLpInfoService;

    @Resource
    private MultiLpStrategyService multiLpStrategyService;

    @GetMapping("/get_strategy")
    @ApiOperation(value = "查询风控策略")
    public CommonResult<List<MultiLpStrategyVO>> queryStrategy(@RequestParam Long infoId){
        List<MultiLpStrategyVO>  strategies = multiLpStrategyService.getStrategyForInfoId(infoId);
        return CommonResult.success(strategies);
    }

    @GetMapping("/get_remove_type")
    @ApiOperation(value = "撤出方式字典")
    public CommonResult<List<DictVo>> getDetailStatus() {
        return CommonResult.success(LpWithdrawTypeEnum.toDict());
    }

    @GetMapping("/get_symbol")
    @ApiOperation(value = "矿池下的币种")
    public CommonResult<String> getSymbols(@RequestParam Long infoId){
        MultiLpInfo info =multiLpInfoService.getById(infoId);
        String symbols = info.getTokensJson();
        return CommonResult.success(symbols);
    }

    @PostMapping("/edit_strategy")
    @ApiOperation(value = "编辑风控策略")
    public CommonResult<String> editStrategy(@RequestBody MultiLpStrategyReq req) {
        multiLpStrategyService.editStrategy(req.getInfoId(),req.getOnOff(),req.getStrategyList());
        return CommonResult.success();
    }
}
