CREATE TABLE IF NOT EXISTS generated_image_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id VARCHAR(64) NOT NULL COMMENT '任务ID',
    source_image_id BIGINT NULL COMMENT '素材图片ID',
    source_local_path VARCHAR(512) NOT NULL COMMENT '素材图本地路径',
    source_page_url VARCHAR(1024) NULL COMMENT '素材图来源页面',
    image_caption TEXT NULL COMMENT '多模态描述',
    image_tags VARCHAR(512) NULL COMMENT '描述标签，逗号分隔',
    generation_prompt TEXT NULL COMMENT '最终生图提示词',
    generated_image_url VARCHAR(1024) NULL COMMENT '模型返回生成图URL',
    generated_local_path VARCHAR(512) NULL COMMENT '生成图本地路径',
    status VARCHAR(32) NOT NULL DEFAULT 'success' COMMENT 'success/failed',
    error_message VARCHAR(1024) NULL COMMENT '失败原因',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_task_id (task_id),
    KEY idx_source_image_id (source_image_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='多模态生成图片记录表';
