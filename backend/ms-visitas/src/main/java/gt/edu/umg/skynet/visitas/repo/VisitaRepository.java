package gt.edu.umg.skynet.visitas.repo;

import gt.edu.umg.skynet.visitas.domain.Visita;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Consultas de visitas.
 *
 * Nota importante sobre los filtros opcionales: se usa el patron
 * "(:param is null or campo = :param)" para que un filtro vacio no restrinja
 * el resultado. PostgreSQL no puede deducir el tipo de un parametro cuando
 * llega como nulo, por eso cada parametro se declara con su tipo mediante
 * cast (::timestamp, ::bigint). Sin ese cast la consulta falla con el error
 * "could not determine data type of parameter".
 */
public interface VisitaRepository extends JpaRepository<Visita, Long> {

    @Query("""
            select v from Visita v
            where (cast(:desde as LocalDateTime) is null or v.fechaProgramada >= :desde)
              and (cast(:hasta as LocalDateTime) is null or v.fechaProgramada < :hasta)
              and (cast(:estadoId as Long) is null or v.estado.id = :estadoId)
              and (cast(:tecnicoId as Long) is null or v.tecnicoId = :tecnicoId)
              and (cast(:clienteId as Long) is null or v.clienteId = :clienteId)
              and (cast(:texto as String) is null or lower(coalesce(v.observaciones, '')) like :texto)
            """)
    Page<Visita> buscar(@Param("desde") LocalDateTime desde,
                        @Param("hasta") LocalDateTime hasta,
                        @Param("estadoId") Long estadoId,
                        @Param("tecnicoId") Long tecnicoId,
                        @Param("clienteId") Long clienteId,
                        @Param("texto") String texto,
                        Pageable pageable);

    @Query("""
            select v from Visita v
            where (cast(:desde as LocalDateTime) is null or v.fechaProgramada >= :desde)
              and (cast(:hasta as LocalDateTime) is null or v.fechaProgramada < :hasta)
              and (cast(:estadoId as Long) is null or v.estado.id = :estadoId)
              and (cast(:tecnicoId as Long) is null or v.tecnicoId = :tecnicoId)
              and (cast(:clienteId as Long) is null or v.clienteId = :clienteId)
            order by v.fechaProgramada asc
            """)
    List<Visita> buscarParaReporte(@Param("desde") LocalDateTime desde,
                                   @Param("hasta") LocalDateTime hasta,
                                   @Param("estadoId") Long estadoId,
                                   @Param("tecnicoId") Long tecnicoId,
                                   @Param("clienteId") Long clienteId);

    List<Visita> findByTecnicoIdAndFechaProgramadaBetweenOrderByFechaProgramadaAsc(
            Long tecnicoId, LocalDateTime desde, LocalDateTime hasta);

    List<Visita> findByFechaProgramadaBetweenOrderByFechaProgramadaAsc(LocalDateTime desde, LocalDateTime hasta);

    long countByEstadoId(Long estadoId);

    long countByEstadoIdAndFechaProgramadaBetween(Long estadoId, LocalDateTime desde, LocalDateTime hasta);

    long countByFechaProgramadaBetween(LocalDateTime desde, LocalDateTime hasta);

    long countByTecnicoIdAndFechaProgramadaBetween(Long tecnicoId, LocalDateTime desde, LocalDateTime hasta);

    long countByTecnicoIdAndEstadoIdAndFechaProgramadaBetween(
            Long tecnicoId, Long estadoId, LocalDateTime desde, LocalDateTime hasta);

    boolean existsByTecnicoIdAndFechaProgramada(Long tecnicoId, LocalDateTime fechaProgramada);

    boolean existsByTecnicoIdAndFechaProgramadaAndIdNot(Long tecnicoId, LocalDateTime fechaProgramada, Long id);

    boolean existsByClienteId(Long clienteId);

    @Query("select count(v) from Visita v where v.estado.id = :estadoId and v.fechaProgramada < :corte")
    long contarVencidas(@Param("estadoId") Long estadoId, @Param("corte") LocalDateTime corte);
}
