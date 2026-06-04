package com.library.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.library.book.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 原子扣减库存：仅当库存充足时扣减成功（返回受影响行数）。
     */
    @Update("UPDATE tb_book SET stock = stock - #{count}, update_time = NOW() " +
            "WHERE id = #{id} AND stock >= #{count} AND deleted = 0")
    int decreaseStock(@Param("id") Long id, @Param("count") int count);

    /**
     * 归还时恢复库存。
     */
    @Update("UPDATE tb_book SET stock = stock + #{count}, update_time = NOW() " +
            "WHERE id = #{id} AND deleted = 0")
    int increaseStock(@Param("id") Long id, @Param("count") int count);
}
