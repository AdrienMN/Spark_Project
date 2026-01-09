package fr.esilv;

import java.io.Serializable;

public class Address implements Serializable {
    private String id;
    private String id_fantoir;
    private String numero;
    private String rep;
    private String nom_voie;
    private String code_postal;
    private String code_insee;
    private String nom_commune;
    private String code_insee_ancienne_commune;
    private String nom_ancienne_commune;
    private Double x;
    private Double y;
    private Double lon;
    private Double lat;
    private String type_position;
    private String alias;
    private String nom_ld;
    private String libelle_acheminement;
    private String nom_afnor;
    private String source_position;
    private String source_nom_voie;
    private String certification_commune;
    private String cad_parcelles;
    
    // Constructors
    public Address() {}
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getId_fantoir() { return id_fantoir; }
    public void setId_fantoir(String id_fantoir) { this.id_fantoir = id_fantoir; }
    
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    
    public String getRep() { return rep; }
    public void setRep(String rep) { this.rep = rep; }
    
    public String getNom_voie() { return nom_voie; }
    public void setNom_voie(String nom_voie) { this.nom_voie = nom_voie; }
    
    public String getCode_postal() { return code_postal; }
    public void setCode_postal(String code_postal) { this.code_postal = code_postal; }
    
    public String getCode_insee() { return code_insee; }
    public void setCode_insee(String code_insee) { this.code_insee = code_insee; }
    
    public String getNom_commune() { return nom_commune; }
    public void setNom_commune(String nom_commune) { this.nom_commune = nom_commune; }
    
    public String getCode_insee_ancienne_commune() { return code_insee_ancienne_commune; }
    public void setCode_insee_ancienne_commune(String code_insee_ancienne_commune) { 
        this.code_insee_ancienne_commune = code_insee_ancienne_commune; 
    }
    
    public String getNom_ancienne_commune() { return nom_ancienne_commune; }
    public void setNom_ancienne_commune(String nom_ancienne_commune) { 
        this.nom_ancienne_commune = nom_ancienne_commune; 
    }
    
    public Double getX() { return x; }
    public void setX(Double x) { this.x = x; }
    
    public Double getY() { return y; }
    public void setY(Double y) { this.y = y; }
    
    public Double getLon() { return lon; }
    public void setLon(Double lon) { this.lon = lon; }
    
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    
    public String getType_position() { return type_position; }
    public void setType_position(String type_position) { this.type_position = type_position; }
    
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    
    public String getNom_ld() { return nom_ld; }
    public void setNom_ld(String nom_ld) { this.nom_ld = nom_ld; }
    
    public String getLibelle_acheminement() { return libelle_acheminement; }
    public void setLibelle_acheminement(String libelle_acheminement) { 
        this.libelle_acheminement = libelle_acheminement; 
    }
    
    public String getNom_afnor() { return nom_afnor; }
    public void setNom_afnor(String nom_afnor) { this.nom_afnor = nom_afnor; }
    
    public String getSource_position() { return source_position; }
    public void setSource_position(String source_position) { this.source_position = source_position; }
    
    public String getSource_nom_voie() { return source_nom_voie; }
    public void setSource_nom_voie(String source_nom_voie) { this.source_nom_voie = source_nom_voie; }
    
    public String getCertification_commune() { return certification_commune; }
    public void setCertification_commune(String certification_commune) { 
        this.certification_commune = certification_commune; 
    }
    
    public String getCad_parcelles() { return cad_parcelles; }
    public void setCad_parcelles(String cad_parcelles) { this.cad_parcelles = cad_parcelles; }
}
