package ru.altgtu.spisok.dto;

public class AdmissionResultRow {
    private String vuzName;
    private String facultyName;
    private String profileName;
    private String osnov;
    private String forma;
    private Integer prohodnoi;
    private Integer god;
    private Integer stoimost;
    private Integer kolMest;
    private Integer totalScore;
    private Boolean canAdmit;
    private String[] missingSubjects;
    private String[] usedSubjects;

    public AdmissionResultRow(String vuzName, String facultyName, String profileName,
                              String osnov, String forma,
                              Integer prohodnoi, Integer god,
                              Integer stoimost, Integer kolMest,
                              Integer totalScore, Boolean canAdmit,
                              String[] missingSubjects, String[] usedSubjects) {
        this.vuzName = vuzName;
        this.facultyName = facultyName;
        this.profileName = profileName;
        this.osnov = osnov;
        this.forma = forma;
        this.prohodnoi = prohodnoi;
        this.god = god;
        this.stoimost = stoimost;
        this.kolMest = kolMest;
        this.totalScore = totalScore;
        this.canAdmit = canAdmit;
        this.missingSubjects = missingSubjects;
        this.usedSubjects = usedSubjects;
    }

    public String getVuzName() { return vuzName; }
    public String getFacultyName() { return facultyName; }
    public String getProfileName() { return profileName; }
    public String getOsnov() { return osnov; }
    public String getForma() { return forma; }
    public Integer getProhodnoi() { return prohodnoi; }
    public Integer getGod() { return god; }
    public Integer getStoimost() { return stoimost; }
    public Integer getKolMest() { return kolMest; }
    public Integer getTotalScore() { return totalScore; }
    public Boolean getCanAdmit() { return canAdmit; }
    public String[] getMissingSubjects() { return missingSubjects; }
    public String[] getUsedSubjects() { return usedSubjects; }
}
