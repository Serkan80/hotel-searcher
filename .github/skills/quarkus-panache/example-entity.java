package com.bmwgroup.fs.fleetreporting.queryservice.domain.pg;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Immutable;

import java.util.List;

import static jakarta.persistence.FetchType.LAZY;

// Read-only entity: annotate @Immutable, use PanacheEntityBase (custom ID), public fields.
// Package determines datasource: domain.pg.* → PostgreSQL, domain.snowflake.* → Snowflake.
@Entity
@Immutable
@Table(name = "T_EXAMPLE")
public class ExampleEntity extends PanacheEntityBase {

    @Id
    @Column(name = "ID")
    public long id;

    @Column(name = "NAME")
    public String name;

    // @ManyToOne: always LAZY
    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "FK_PARENT")
    public ParentEntity parent;

    // @OneToMany: always LAZY + @BatchSize to prevent N+1. Never omit @BatchSize.
    @OneToMany(fetch = LAZY)
    @BatchSize(size = 500)
    @JoinColumn(name = "FK_EXAMPLE")
    public List<ChildEntity> children;

    // Static finders live on the entity. Project to DTO — never return raw entity from REST.
    public static List<ExampleDTO> findByParentId(long parentId) {
        return find("parent.id", parentId)
                .project(ExampleDTO.class)
                .list();
    }

    // Dynamic query: build JPQL string + parameters map, pass to find().
    public static List<ExampleDTO> search(SearchParams params) {
        var where = new DynamicQuery()
                .selectClauses(
                    "lower(firstname) = :firstname",
                    "lastname",
                    "age >= :minAge"
                )
                .paramsFromDto(params)
                .build();

        return find(where.query(), where.params())
                .project(ExampleDTO.class)
                .list();
    }

    public static List<ExampleDTO> update(Long id, UpdateParams params) {
        var set = new DynamicQuery()
                .updateClauses(
                    "firstname",
                    "lastname",
                    "age"
                )
                .where("id = :id")
                .paramsFromDto(params, id)
                .build();

        return update(set.query(), set.params())
                .project(ExampleDTO.class)
                .list();
    }
}
