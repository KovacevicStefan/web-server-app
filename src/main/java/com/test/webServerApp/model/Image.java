package com.test.webServerApp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "Image", schema = "public")
@NamedQuery(name="Image.findAll", query="SELECT i FROM Image i")
public class Image {

    @Id
    @SequenceGenerator(name="IMAGE_ID_GENERATOR", sequenceName="IMAGE_SEQ", allocationSize=1)
    @GeneratedValue(strategy=GenerationType.SEQUENCE, generator="IMAGE_ID_GENERATOR")
    private Long id;
    private String url;

    @Column(name="creation_date")
    private LocalDateTime creationDate;

}
