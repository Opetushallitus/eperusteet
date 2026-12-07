package fi.vm.sade.eperusteet.repository;

import fi.vm.sade.eperusteet.domain.Kieli;
import fi.vm.sade.eperusteet.domain.maarays.Maarays;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysLiittyyTyyppi;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysTila;
import fi.vm.sade.eperusteet.domain.maarays.MaaraysTyyppi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaaraysRepository extends JpaRepository<Maarays, Long> {

    @Query("SELECT DISTINCT m, teksti.teksti as nimi, m.voimassaoloAlkaa " +
            "FROM Maarays m " +
            "LEFT JOIN m.nimi nimi " +
            "LEFT JOIN nimi.teksti teksti " +
            "LEFT JOIN m.koulutustyypit kt " +
            "LEFT JOIN m.asiasanat ast " +
            "LEFT JOIN ast.asiasana asiasana " +
            "WHERE 1 = 1 " +
            "AND (:maaraysId is null OR m.id = :maaraysId) " +
            "AND teksti.kieli = :kieli " +
            "AND KEY(ast) = :kieli " +
            "AND (:koulutustyypit IS NULL OR kt in (:koulutustyypit)) " +
            "AND (:tyyppi is null OR m.tyyppi = :tyyppi) " +
            "AND (:nimi is null OR LOWER(teksti.teksti) LIKE LOWER(CONCAT('%',:nimi,'%')) OR LOWER(asiasana) LIKE LOWER(CONCAT('%',:nimi,'%'))) " +
            "AND m.tila IN (:tilat) " +
            "AND (:julkinen is false OR m.tila = fi.vm.sade.eperusteet.domain.maarays.MaaraysTila.JULKAISTU OR m.julkaistuEnnenPoistoa is true) " +
            "AND (" +
            "       (:tuleva is false AND :voimassa is false AND :paattynyt is false) " +
            "       OR (:tuleva is true AND m.voimassaoloAlkaa > CURRENT_DATE)" +
            "       OR (:voimassa is true AND m.voimassaoloAlkaa <= CURRENT_DATE AND (m.voimassaoloLoppuu IS NULL OR m.voimassaoloLoppuu >= CURRENT_DATE))" +
            "       OR (:paattynyt is true AND m.voimassaoloLoppuu IS NOT NULL AND m.voimassaoloLoppuu < CURRENT_DATE)" +
            ")")
    Page<Object[]> haeMaaraykset(
            @Param("nimi") String nimi,
            @Param("kieli") Kieli kieli,
            @Param("tyyppi") MaaraysTyyppi tyyppi,
            @Param("koulutustyypit") List<String> koulutustyypit,
            @Param("tilat") List<MaaraysTila> tilat,
            @Param("julkinen") boolean julkinen,
            @Param("maaraysId") Long maaraysId,
            @Param("tuleva") boolean tuleva,
            @Param("voimassa") boolean voimassa,
            @Param("paattynyt") boolean paattynyt,
            Pageable pageable);

    @Query("SELECT DISTINCT k FROM Maarays m JOIN m.koulutustyypit k")
    List<String> findDistinctKoulutustyypit();

    List<Maarays> findByTilaNot(MaaraysTila tila);

    Maarays findFirstByPerusteIdAndLiittyyTyyppiAndTilaNotOrderByLuotuAsc(Long perusteId, MaaraysLiittyyTyyppi liittyyTyyppi, MaaraysTila tila);

    List<Maarays> findByPerusteIdAndLiittyyTyyppiInAndTilaNot(Long perusteId, List<MaaraysLiittyyTyyppi> liittyyTyypit, MaaraysTila tila);

    List<Maarays> findByPerusteIdAndLiittyyTyyppiInAndTila(Long perusteId, List<MaaraysLiittyyTyyppi> liittyyTyypit, MaaraysTila tila);

    List<Maarays> findByPerusteIdAndTila(Long perusteId, MaaraysTila tila);

    List<Maarays> findByKorvattavatMaarayksetIdIn(List<Long> maaraysId);

    List<Maarays> findByMuutettavatMaarayksetIdIn(List<Long> maaraysId);

}
