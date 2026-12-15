package model;

import java.time.LocalDateTime;

public class Borrower extends BaseEntity {

    private String schoolIdNumber;
    private String fullName;
    private String borrowerType;
    private String departmentCourse;
    private String contactInfo;
    private String accountStatus;

    public Borrower() {
        super();
        this.borrowerType = "STUDENT";
        this.accountStatus = "ACTIVE";
    }

    public Borrower(int id, String schoolIdNumber, String fullName,
            String borrowerType, String departmentCourse,
            String contactInfo, String accountStatus,
            LocalDateTime createdAt) {

        super(id, createdAt);
        setSchoolIdNumber(schoolIdNumber);
        setFullName(fullName);
        setBorrowerType(borrowerType);
        setDepartmentCourse(departmentCourse);
        setContactInfo(contactInfo);
        setAccountStatus(accountStatus);
    }

    public String getSchoolIdNumber() {
        return schoolIdNumber;
    }

    public void setSchoolIdNumber(String schoolIdNumber) {
        if (schoolIdNumber == null || schoolIdNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("School ID is required.");
        }
        this.schoolIdNumber = schoolIdNumber.trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        this.fullName = fullName.trim();
    }

    public String getBorrowerType() {
        return borrowerType;
    }

    public void setBorrowerType(String borrowerType) {
        if (borrowerType == null || borrowerType.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower type is required.");
        }
        this.borrowerType = borrowerType.trim().toUpperCase();
    }

    public String getDepartmentCourse() {
        return departmentCourse;
    }

    public void setDepartmentCourse(String departmentCourse) {
        if (departmentCourse == null || departmentCourse.trim().isEmpty()) {
            throw new IllegalArgumentException("Department/course is required.");
        }
        this.departmentCourse = departmentCourse.trim();
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        if (contactInfo == null || contactInfo.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact information is required.");
        }
        this.contactInfo = contactInfo.trim();
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        if (accountStatus == null || accountStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Account status is required.");
        }
        this.accountStatus = accountStatus.trim().toUpperCase();
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(accountStatus);
    }

    @Override
    public String getEntityType() {
        return "BORROWER";
    }

    @Override
    public String toString() {
        return schoolIdNumber + " - " + fullName;
    }
}
