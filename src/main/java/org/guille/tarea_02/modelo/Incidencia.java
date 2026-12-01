package org.guille.tarea_02.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="incidencia")
public class Incidencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Builder.Default
    @Column(nullable = false, length = 150)
    private String titulo="Incidencia n_0";

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Column(name = "fecha")
    private LocalDate fecha_de_creacion;

    @Column(name="fecha_fin")
    private LocalDate fecha_final;

    @Enumerated(EnumType.STRING)
    @Column
    private Estado estado;

    // Se ejecuta automáticamente antes de insertar una nueva incidencia
    @PrePersist
    protected void onCreate() {
        this.fecha_de_creacion=LocalDate.now();
        this.estado=Estado.ABIERTA;
    }


    // Se ejecuta automáticamente antes de actualizar un usuario existente
    @PreUpdate
    protected void onUpdate() {
        if(this.estado==Estado.RESUELTA){
            this.fecha_final=LocalDate.now();
        }
    }


    @ManyToOne
    @JoinColumn(name = "autor", nullable = false)
    private AuthUser usuario;


    public enum Estado{
        ABIERTA,
        EN_PROCESO,
        RESUELTA
    }


}
