package cn.wisteria.rabbit.dto;

import java.time.LocalDateTime;

public class DemoDto {

    private long id;

    private String name;

    private LocalDateTime createTime;

    public DemoDto() {
    }

    public DemoDto(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public DemoDto(long id, String name, LocalDateTime createTime) {
        this.id = id;
        this.name = name;
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "DemoDto{" +
            "id=" + id +
            ", name='" + name + '\'' +
            ", createTime='" + createTime + '\'' +
            '}';
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
