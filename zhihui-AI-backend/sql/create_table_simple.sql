-- 用户表
CREATE TABLE IF NOT EXISTS zh_user
(
    id           bigint auto_increment primary key,
    userAccount  varchar(256)                           not null,
    userPassword varchar(512)                           not null,
    unionId      varchar(256)                           null,
    mpOpenId     varchar(256)                           null,
    userName     varchar(256)                           null,
    userAvatar   varchar(1024)                          null,
    userProfile  varchar(512)                           null,
    userRole     varchar(256) default 'user'            not null,
    apiKey       varchar(512)                           null,
    createTime   datetime     default CURRENT_TIMESTAMP not null,
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    isDelete     tinyint      default 0                 not null,
    index idx_unionId (unionId)
) COLLATE = utf8mb4_unicode_ci;

-- 应用表
CREATE TABLE IF NOT EXISTS zh_app
(
    id              bigint auto_increment primary key,
    appName         varchar(128)                       not null,
    appDesc         varchar(2048)                      null,
    appIcon         varchar(1024)                      null,
    appType         tinyint  default 0                 not null,
    scoringStrategy tinyint  default 0                 not null,
    reviewStatus    int      default 0                 not null,
    reviewMessage   varchar(512)                       null,
    reviewerId      bigint                             null,
    reviewTime      datetime                           null,
    userId          bigint                             not null,
    createTime      datetime default CURRENT_TIMESTAMP not null,
    updateTime      datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    isDelete        tinyint  default 0                 not null,
    index idx_appName (appName)
) COLLATE = utf8mb4_unicode_ci;

-- 题目表
CREATE TABLE IF NOT EXISTS zh_question
(
    id              bigint auto_increment primary key,
    questionContent text                               null,
    appId           bigint                             not null,
    userId          bigint                             not null,
    createTime      datetime default CURRENT_TIMESTAMP not null,
    updateTime      datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    isDelete        tinyint  default 0                 not null,
    index idx_appId (appId)
) COLLATE = utf8mb4_unicode_ci;

-- 评分结果表
CREATE TABLE IF NOT EXISTS zh_scoring_result
(
    id               bigint auto_increment primary key,
    resultName       varchar(128)                       not null,
    resultDesc       text                               null,
    resultPicture    varchar(1024)                      null,
    resultProp       varchar(128)                       null,
    resultScoreRange int                                null,
    appId            bigint                             not null,
    userId           bigint                             not null,
    createTime       datetime default CURRENT_TIMESTAMP not null,
    updateTime       datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    isDelete         tinyint  default 0                 not null,
    index idx_appId (appId)
) COLLATE = utf8mb4_unicode_ci;

-- 用户答题记录表
CREATE TABLE IF NOT EXISTS zh_user_answer
(
    id              bigint auto_increment primary key,
    appId           bigint                             not null,
    appType         tinyint  default 0                 not null,
    scoringStrategy tinyint  default 0                 not null,
    choices         text                               null,
    resultId        bigint                             null,
    resultName      varchar(128)                       null,
    resultDesc      text                               null,
    resultPicture   varchar(1024)                      null,
    resultScore     int                                null,
    userId          bigint                             not null,
    createTime      datetime default CURRENT_TIMESTAMP not null,
    updateTime      datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    isDelete        tinyint  default 0                 not null,
    index idx_appId (appId),
    index idx_userId (userId)
) COLLATE = utf8mb4_unicode_ci;

-- 用户答题记录分表 0
CREATE TABLE IF NOT EXISTS zh_user_answer_0
(
    id              bigint auto_increment primary key,
    appId           bigint                             not null,
    appType         tinyint  default 0                 not null,
    scoringStrategy tinyint  default 0                 not null,
    choices         text                               null,
    resultId        bigint                             null,
    resultName      varchar(128)                       null,
    resultDesc      text                               null,
    resultPicture   varchar(1024)                      null,
    resultScore     int                                null,
    userId          bigint                             not null,
    createTime      datetime default CURRENT_TIMESTAMP not null,
    updateTime      datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    isDelete        tinyint  default 0                 not null,
    index idx_appId (appId),
    index idx_userId (userId)
) COLLATE = utf8mb4_unicode_ci;

-- 用户答题记录分表 1
CREATE TABLE IF NOT EXISTS zh_user_answer_1
(
    id              bigint auto_increment primary key,
    appId           bigint                             not null,
    appType         tinyint  default 0                 not null,
    scoringStrategy tinyint  default 0                 not null,
    choices         text                               null,
    resultId        bigint                             null,
    resultName      varchar(128)                       null,
    resultDesc      text                               null,
    resultPicture   varchar(1024)                      null,
    resultScore     int                                null,
    userId          bigint                             not null,
    createTime      datetime default CURRENT_TIMESTAMP not null,
    updateTime      datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    isDelete        tinyint  default 0                 not null,
    index idx_appId (appId),
    index idx_userId (userId)
) COLLATE = utf8mb4_unicode_ci;

-- 帖子表
CREATE TABLE IF NOT EXISTS zh_post
(
    id          bigint auto_increment primary key,
    title       varchar(512)                       null,
    content     text                               null,
    tags        varchar(1024)                      null,
    thumbNum    int      default 0                 not null,
    favourNum   int      default 0                 not null,
    userId      bigint                             not null,
    createTime  datetime default CURRENT_TIMESTAMP not null,
    updateTime  datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP,
    isDelete    tinyint  default 0                 not null,
    index idx_userId (userId)
) COLLATE = utf8mb4_unicode_ci;

-- 帖子点赞表
CREATE TABLE IF NOT EXISTS zh_post_thumb
(
    id         bigint auto_increment primary key,
    postId     bigint                             not null,
    userId     bigint                             not null,
    createTime datetime default CURRENT_TIMESTAMP not null,
    index idx_postId (postId),
    index idx_userId (userId)
) COLLATE = utf8mb4_unicode_ci;

-- 帖子收藏表
CREATE TABLE IF NOT EXISTS zh_post_favour
(
    id         bigint auto_increment primary key,
    postId     bigint                             not null,
    userId     bigint                             not null,
    createTime datetime default CURRENT_TIMESTAMP not null,
    index idx_postId (postId),
    index idx_userId (userId)
) COLLATE = utf8mb4_unicode_ci;

-- 消息通知表
CREATE TABLE IF NOT EXISTS zh_notification
(
    id          bigint auto_increment primary key,
    userId      bigint                             not null,
    title       varchar(256)                       not null,
    content     text                               null,
    type        int      default 0                 not null,
    isRead      tinyint  default 0                 not null,
    relatedId   bigint                             null,
    relatedType varchar(64)                        null,
    createTime  datetime default CURRENT_TIMESTAMP not null,
    index idx_userId (userId)
) COLLATE = utf8mb4_unicode_ci;
