package com.example.flashcard.entinies;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.List;
@Entity(tableName = "folders")
public class FolderEntity implements Parcelable {


    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private List<CourseEntity> courseEntityLíst;
    private String user_image;
    private String description;
    private String user_name;

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public FolderEntity (){}
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }



    public List<CourseEntity> getCourseEntityLíst() {
        return courseEntityLíst;
    }

    public void setCourseEntityLíst(List<CourseEntity> courseEntityLíst) {
        this.courseEntityLíst = courseEntityLíst;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public String getUser_image() {
        return user_image;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setUser_image(String user_image) {
        this.user_image = user_image;
    }

    protected FolderEntity(Parcel in) {
        id = in.readInt();
        name = in.readString();
        courseEntityLíst = in.createTypedArrayList(CourseEntity.CREATOR);
        user_image = in.readString();
        description = in.readString();
        user_name = in.readString();
    }

    public static final Creator<FolderEntity> CREATOR = new Creator<FolderEntity>() {
        @Override
        public FolderEntity createFromParcel(Parcel in) {
            return new FolderEntity(in);
        }

        @Override
        public FolderEntity[] newArray(int size) {
            return new FolderEntity[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(name);
        dest.writeTypedList(courseEntityLíst);
        dest.writeString(user_image);
        dest.writeString(description);
        dest.writeString(user_name);

    }
}
