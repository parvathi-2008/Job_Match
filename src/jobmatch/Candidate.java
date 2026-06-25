package jobmatch;

import java.io.Serializable;

public class Candidate implements Serializable {
    private static final long serialVersionUID = 1L;
    int id;
    String name;
    String skill;
    int experience;
    double score;

    public Candidate(int id, String name, String skill, int experience, double score) {
        this.id = id;
        this.name = name;
        this.skill = skill;
        this.experience = experience;
        this.score = score;
    }

    public String toFileString() {
        return id + "," + name + "," + skill + "," + experience + "," + score;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name + " | Skill: " + skill +
               " | Experience: " + experience + " years | Score: " + score;
    }
}
