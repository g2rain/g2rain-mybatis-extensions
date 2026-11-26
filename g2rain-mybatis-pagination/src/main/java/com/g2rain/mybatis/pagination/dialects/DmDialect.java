package com.g2rain.mybatis.pagination.dialects;

import com.g2rain.mybatis.pagination.Dialect;
import com.g2rain.mybatis.pagination.DialectModel;

/**
 * 达梦（DM）数据库分页方言实现类。
 * <p>
 * 达梦同时支持 {@code LIMIT ... OFFSET ...}、{@code ROWNUM} 与 {@code OFFSET ... FETCH} 等分页写法，
 * 且 {@code LIMIT} 为其原生语法，不依赖兼容模式。本方言统一生成：
 * <pre>
 *   SELECT ... FROM ... [WHERE ...] ORDER BY ... LIMIT ? OFFSET ?;
 * </pre>
 * 当 offset 为 0 时，可优化为仅使用 LIMIT ?。
 * <p>
 * <b>注意：</b>此类仅生成分页 SQL，不执行查询。
 *
 * @author alpha
 * @since 2026/11/26
 */
public class DmDialect implements Dialect {

    /**
     * 构建达梦分页 SQL 语句。
     *
     * @param originalSql 原始 SQL 语句
     * @param offset      分页偏移量（起始行）
     * @param limit       分页大小（每页条数）
     * @return {@link DialectModel} 分页模型对象，包含分页 SQL 与参数消费逻辑
     */
    @Override
    public DialectModel buildPaginationSql(String originalSql, long offset, long limit) {
        StringBuilder sql = new StringBuilder(originalSql).append(" LIMIT ").append("?");

        // 当 offset 为 0 时，仅需单个参数
        if (offset == 0L) {
            return new DialectModel(sql.toString(), limit).setConsumer(true);
        }

        sql.append(" OFFSET ").append("?");

        // 参数顺序：limit、offset
        return new DialectModel(sql.toString(), limit, offset).setConsumerChain();
    }
}
