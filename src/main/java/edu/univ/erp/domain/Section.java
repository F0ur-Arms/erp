package edu.univ.erp.domain;

/**
 * Domain model for Section
 */
public class Section {
    private int id;
    private String courseCode;
    private Integer instructorId;
    private String dayTime;
    private String room;
    private int capacity;
    private String semester;
    private int year;

    public Section() {}

    public Section(int id, String courseCode, Integer instructorId, String dayTime,
                   String room, int capacity, String semester, int year) {
        this.id = id;
        this.courseCode = courseCode;
        this.instructorId = instructorId;
        this.dayTime = dayTime;
        this.room = room;
        this.capacity = capacity;
        this.semester = semester;
        this.year = year;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public Integer getInstructorId() { return instructorId; }
    public void setInstructorId(Integer instructorId) { this.instructorId = instructorId; }

    public String getDayTime() { return dayTime; }
    public void setDayTime(String dayTime) { this.dayTime = dayTime; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
}

