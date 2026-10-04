package com.jobverify.entity;

public interface LongIdDocument {
    Long getId();
    void setId(Long id);
    default void initializeForInsert() {}
}
