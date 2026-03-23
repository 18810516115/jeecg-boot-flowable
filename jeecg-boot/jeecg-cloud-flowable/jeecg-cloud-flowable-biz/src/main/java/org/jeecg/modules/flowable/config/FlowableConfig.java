package org.jeecg.modules.flowable.config;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import org.flowable.engine.*;
import org.flowable.spring.ProcessEngineFactoryBean;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.io.IOException;

@Configuration
public class FlowableConfig {

    /**
     * 关键修改：直接注入 master 数据源
     * 注意：这里的数据源名称需要根据 JeecgBoot 的配置确认
     * 可能是 masterDataSource，也可能是 dataSource 然后通过 @Primary 区分
     */
    @Bean
    public SpringProcessEngineConfiguration springProcessEngineConfiguration(@Qualifier("dataSource") DataSource masterDataSource,
                                                                             PlatformTransactionManager transactionManager,
                                                                             ResourcePatternResolver resourcePatternResolver) throws IOException {

        SpringProcessEngineConfiguration config = new SpringProcessEngineConfiguration();

        // 直接使用 master 数据源，不再通过 DynamicRoutingDataSource 获取
        config.setDataSource(getFlowableDataSource(masterDataSource));

        // 事务管理器
        config.setTransactionManager(transactionManager);

        // 数据库更新策略
        config.setDatabaseSchemaUpdate(ProcessEngineConfiguration.DB_SCHEMA_UPDATE_TRUE);

        // 字体设置
        config.setActivityFontName("宋体");
        config.setLabelFontName("宋体");
        config.setAnnotationFontName("宋体");

        // 重要：关闭异步执行器，避免额外的线程问题
        config.setAsyncExecutorActivate(false);

        // 设置历史级别
        config.setHistoryLevel(org.flowable.common.engine.impl.history.HistoryLevel.FULL);

        return config;
    }

    private DataSource getFlowableDataSource(DataSource dataSource) {
        if (dataSource instanceof DynamicRoutingDataSource) {
            return ((DynamicRoutingDataSource) dataSource).getDataSource("master");
        }
        return dataSource;
    }

    @Bean
    public ProcessEngineFactoryBean processEngineFactoryBean(
            SpringProcessEngineConfiguration springProcessEngineConfiguration) {
        ProcessEngineFactoryBean factoryBean = new ProcessEngineFactoryBean();
        factoryBean.setProcessEngineConfiguration(springProcessEngineConfiguration);
        return factoryBean;
    }

    @Bean
    public ProcessEngine processEngine(ProcessEngineFactoryBean processEngineFactoryBean) throws Exception {
        return processEngineFactoryBean.getObject();
    }

    @Bean
    public RepositoryService repositoryService(ProcessEngine processEngine) {
        return processEngine.getRepositoryService();
    }

    @Bean
    public RuntimeService runtimeService(ProcessEngine processEngine) {
        return processEngine.getRuntimeService();
    }

    @Bean
    public TaskService taskService(ProcessEngine processEngine) {
        return processEngine.getTaskService();
    }

    @Bean
    public HistoryService historyService(ProcessEngine processEngine) {
        return processEngine.getHistoryService();
    }

    @Bean
    public ManagementService managementService(ProcessEngine processEngine) {
        return processEngine.getManagementService();
    }

    @Bean
    public FormService formService(ProcessEngine processEngine) {
        return processEngine.getFormService();
    }

    @Bean
    public IdentityService identityService(ProcessEngine processEngine) {
        return processEngine.getIdentityService();
    }
}
