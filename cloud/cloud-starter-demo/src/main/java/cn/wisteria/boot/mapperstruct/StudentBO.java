package cn.wisteria.boot.mapperstruct;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class StudentBO {

    private Integer id;
    private String name;
    private Integer age;
    private String sex;
    private Date birthday;

/*

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StudentBO studentBO = (StudentBO) o;
        return Objects.equals(id, studentBO.id) && Objects.equals(name, studentBO.name) && Objects.equals(age, studentBO.age) && Objects.equals(sex, studentBO.sex) && Objects.equals(birthday, studentBO.birthday);
    }

    @Override
    public String toString() {
        return "StudentBO{" +
            "id=" + id +
            ", name='" + name + '\'' +
            ", age=" + age +
            ", sex='" + sex + '\'' +
            ", birthday=" + birthday +
            '}';
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, age, sex, birthday);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public Date getBirthday() {
        return birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

*/

}
