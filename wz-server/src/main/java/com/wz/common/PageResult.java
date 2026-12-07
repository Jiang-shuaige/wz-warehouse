package com.wz.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PageResult<T> extends Result<List<T>> {

    private long total;
    private int pageSize;
    private int pageNum;

    public static <T> PageResult<T> success(Page<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setCode(200);
        result.setMsg("success");
        result.setData(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageSize((int) page.getSize());
        result.setPageNum((int) page.getCurrent());
        return result;
    }
}
