package com.huobi.mercury.dataware.job;

import com.huobi.mercury.dataware.common.config.HoogleProjectConfig;
import com.huobi.mercury.dataware.enums.HoogleDataSynchroOperationEnum;
import com.huobi.mercury.dataware.enums.LendingProjectCodeEnum;
import com.huobi.mercury.dataware.enums.ProjectCodeEnum;
import com.huobi.mercury.dataware.manager.DataSynchroManager;
import com.huobi.mercury.dataware.model.po.SnapshotLendingProject;
import com.huobi.mercury.dataware.model.po.SnapshotPool;
import com.huobi.mercury.dataware.service.SnapshotLendingProjectService;
import com.huobi.mercury.dataware.service.SnapshotPoolService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class HoogleEnrichJob {

    @Autowired
    private SnapshotPoolService snapshotPoolService;

    @Autowired
    private SnapshotLendingProjectService snapshotLeadingProjectService;

    @Resource
    private HoogleProjectConfig hoogleProjectConfig;


    @Autowired
    private DataSynchroManager dataSynchroManager;

    /**
     * 项目快照解析入库
     */
    @XxlJob("HoogleEnrichSnapshotProject")
    public void enrichSnapshotProject(){
        Long snapshotTime = LocalDateTime.now().toEpochSecond(ZoneOffset.of("+8"));
//        this.enrichSnapshotPool(snapshotTime);
//        this.enrichSnapshotLeadingProject(snapshotTime);

        this.enrichSnapshotFromHoogle(snapshotTime,hoogleProjectConfig.all());
    }


    /**
     * project latest synchro--- hoogle to latest ，chains not support by hoogle kafka
     */
    @XxlJob("projectSynchroUnSupportByHoogleMq")
    public void projectSynchroUnSupportByHoogleMq(){
        dataSynchroManager.dataSynchroUnSupportedByHoogleMq(HoogleDataSynchroOperationEnum.PROJECT_SYN);
    }

    @XxlJob("projectSnapshotFromLatest")
    public void projectSnapshotFromLatest(){
        dataSynchroManager.dataSnapshot(HoogleDataSynchroOperationEnum.PROJECT_SYN);
    }

    @XxlJob("latestDataInit")
    public void latestDataInit(){
        dataSynchroManager.dataInit();
    }


    /**
     * 项目快照信息解析入库
     * @param snapshotTime
     */
    @Transactional
    public void enrichSnapshotFromHoogle(Long snapshotTime, List<HoogleProjectConfig.ProjectProperties> all){
        List<SnapshotPool> snapshotPools = new ArrayList<>();
        List<SnapshotLendingProject> snapshotLendingProjects = new ArrayList<>();
        for(HoogleProjectConfig.ProjectProperties projectProperties:all){
            if(projectProperties.getType().equals(HoogleProjectConfig.ProjectType.LENDING)){
                snapshotLendingProjects.addAll(snapshotLeadingProjectService.snapshotLendingProjectsFromHoogle(projectProperties,snapshotTime)) ;

            }else{
                snapshotPools.addAll(snapshotPoolService.snapshotPoolsFromHoogle(projectProperties,snapshotTime)) ;
            }
        }
        log.info("save batch {} snapshotPool item success", snapshotPools.size());
        snapshotPoolService.saveBatch(snapshotPools);
        log.info("save batch {} snapshotLeading item success", snapshotLendingProjects.size());
        snapshotLeadingProjectService.saveBatch(snapshotLendingProjects);
    }


    /**
     * 矿池快照抓取入库
     * @param snapshotTime
     */
    @Transactional
    public void enrichSnapshotPool(Long snapshotTime){
        List<SnapshotPool> list = new ArrayList<>();
       for(ProjectCodeEnum value:ProjectCodeEnum.values() ) {
           try {
              String hoogleProjectCode=value.getHoogleProjectCode();

               if(null!= hoogleProjectCode &&! hoogleProjectCode.isEmpty()) {
                   list.addAll(snapshotPoolService.poolListFromHoogle(value,snapshotTime));
               }
           }catch (Exception e){
               log.warn("snapshotPoolService.batchEnrichAndSave failed", e);
           }
       }
        log.info("save batch {} snapshotPool item success", list.size());
        snapshotPoolService.saveBatch(list);
    }

    /**
     * 借贷项目快照抓取入库
     * @param snapshotTime
     */
    @Transactional
    public void enrichSnapshotLeadingProject(Long snapshotTime){
        List<SnapshotLendingProject> list = new ArrayList<>();

        for(LendingProjectCodeEnum value: LendingProjectCodeEnum.values()){
            try{
                String hoogleProjectCode=value.getHoogleProjectCode();
                if(null!= hoogleProjectCode && !hoogleProjectCode.isEmpty()) {
                    list.addAll(snapshotLeadingProjectService.leadingProjectInfoFromHoogle(value,snapshotTime));
                }
            }catch (Exception e){
                log.warn("snapshotLeadingProject.batchEnrichAndSave failed", e);
            }

        }
        log.info("save batch {} snapshotLeading item success", list.size());
        snapshotLeadingProjectService.saveBatch(list);

    }
}
