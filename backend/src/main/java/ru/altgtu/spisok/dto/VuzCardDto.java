package ru.altgtu.spisok.dto;

public class VuzCardDto {
    private Integer id;
    private String name;
    private String fullName;
    private String imageUrl;
    private Integer budgetPlaces;
    private Integer budgetMinScore;
    private Integer paidPlaces;
    private Integer paidMinScore;
    private Integer paidMinPrice;
    private String gorod;
    private String napravleniya;
    private String exams;
    private Boolean obsheszhitye;
    private Boolean voennayaKafedra;

    public VuzCardDto(Integer id, String name, String fullName, String imageUrl,
                      Integer budgetPlaces, Integer budgetMinScore,
                      Integer paidPlaces, Integer paidMinScore, Integer paidMinPrice,
                      String gorod, String napravleniya, String exams,
                      Boolean obsheszhitye, Boolean voennayaKafedra) {
        this.id = id;
        this.name = name;
        this.fullName = fullName;
        this.imageUrl = imageUrl;
        this.budgetPlaces = budgetPlaces;
        this.budgetMinScore = budgetMinScore;
        this.paidPlaces = paidPlaces;
        this.paidMinScore = paidMinScore;
        this.paidMinPrice = paidMinPrice;
        this.gorod = gorod;
        this.napravleniya = napravleniya;
        this.exams = exams;
        this.obsheszhitye = obsheszhitye;
        this.voennayaKafedra = voennayaKafedra;
    }

    // --- Геттеры и сеттеры (без Lombok) ---
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Integer getBudgetPlaces() { return budgetPlaces; }
    public void setBudgetPlaces(Integer budgetPlaces) { this.budgetPlaces = budgetPlaces; }

    public Integer getBudgetMinScore() { return budgetMinScore; }
    public void setBudgetMinScore(Integer budgetMinScore) { this.budgetMinScore = budgetMinScore; }

    public Integer getPaidPlaces() { return paidPlaces; }
    public void setPaidPlaces(Integer paidPlaces) { this.paidPlaces = paidPlaces; }

    public Integer getPaidMinScore() { return paidMinScore; }
    public void setPaidMinScore(Integer paidMinScore) { this.paidMinScore = paidMinScore; }

    public Integer getPaidMinPrice() { return paidMinPrice; }
    public void setPaidMinPrice(Integer paidMinPrice) { this.paidMinPrice = paidMinPrice; }

    public String getGorod() { return gorod; }
    public void setGorod(String gorod) { this.gorod = gorod; }

    public String getNapravleniya() { return napravleniya; }
    public void setNapravleniya(String napravleniya) { this.napravleniya = napravleniya; }

    public String getExams() { return exams; }
    public void setExams(String exams) { this.exams = exams; }

    public Boolean getObsheszhitye() { return obsheszhitye; }
    public void setObsheszhitye(Boolean obsheszhitye) { this.obsheszhitye = obsheszhitye; }

    public Boolean getVoennayaKafedra() { return voennayaKafedra; }
    public void setVoennayaKafedra(Boolean voennayaKafedra) { this.voennayaKafedra = voennayaKafedra; }
}
