package fi.vm.sade.eperusteet.service.impl.validators;

import fi.vm.sade.eperusteet.domain.KevytTekstiKappale;
import fi.vm.sade.eperusteet.domain.Kieli;
import fi.vm.sade.eperusteet.domain.Koodi;
import fi.vm.sade.eperusteet.domain.KoulutusTyyppi;
import fi.vm.sade.eperusteet.domain.KoulutustyyppiToteutus;
import fi.vm.sade.eperusteet.domain.Peruste;
import fi.vm.sade.eperusteet.domain.PerusteenOsa;
import fi.vm.sade.eperusteet.domain.PerusteenOsaViite;
import fi.vm.sade.eperusteet.domain.Perusteprojekti;
import fi.vm.sade.eperusteet.domain.ProjektiTila;
import fi.vm.sade.eperusteet.domain.TekstiPalanen;
import fi.vm.sade.eperusteet.domain.vst.TavoiteAlue;
import fi.vm.sade.eperusteet.domain.vst.TavoiteAlueTyyppi;
import fi.vm.sade.eperusteet.domain.yl.Taiteenala;
import fi.vm.sade.eperusteet.domain.yl.TaiteenalaVaihe;
import fi.vm.sade.eperusteet.dto.ValidointiKategoria;
import fi.vm.sade.eperusteet.dto.peruste.NavigationNodeDto;
import fi.vm.sade.eperusteet.dto.tutkinnonrakenne.KoodiDto;
import fi.vm.sade.eperusteet.dto.util.LokalisoituTekstiDto;
import fi.vm.sade.eperusteet.dto.util.NavigableLokalisoituTekstiDto;
import fi.vm.sade.eperusteet.repository.PerusteprojektiRepository;
import fi.vm.sade.eperusteet.service.Validator;
import fi.vm.sade.eperusteet.service.exception.BusinessRuleViolationException;
import fi.vm.sade.eperusteet.service.mapping.Dto;
import fi.vm.sade.eperusteet.service.mapping.DtoMapper;
import fi.vm.sade.eperusteet.service.util.Validointi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static fi.vm.sade.eperusteet.domain.TekstiPalanen.tarkistaTekstipalanen;

@Component
@Transactional
public class ValidatorTaiteenperusopetus2026 implements Validator {

    private static final String TAITEENALA_VIRHE = "peruste-validointi-taiteenala-lokalisointi";
    private static final String VAIHE_VIRHE = "peruste-validointi-taiteenalavaihe-lokalisointi";

    @Autowired
    private PerusteprojektiRepository perusteprojektiRepository;

    @Autowired
    @Dto
    private DtoMapper mapper;

    @Override
    public List<Validointi> validate(Long perusteprojektiId, ProjektiTila targetTila) {
        Perusteprojekti projekti = perusteprojektiRepository.findById(perusteprojektiId)
                .orElseThrow(() -> new BusinessRuleViolationException("Projektia ei ole olemassa id:llä: " + perusteprojektiId));

        Validointi validointi = new Validointi(ValidointiKategoria.KIELISISALTO);
        Peruste peruste = projekti.getPeruste();
        if (peruste.getTpoOpetuksenSisalto() != null && peruste.getTpoOpetuksenSisalto().getSisalto() != null) {
            tarkistaSisalto(peruste.getTpoOpetuksenSisalto().getSisalto(), null, peruste.getKielet(), validointi);
        }
        return List.of(validointi);
    }

    private void tarkistaSisalto(PerusteenOsaViite viite, Long taiteenalaViiteId, Set<Kieli> kielet, Validointi validointi) {
        PerusteenOsa perusteenOsa = viite.getPerusteenOsa();

        if (perusteenOsa instanceof Taiteenala taiteenala) {
            taiteenalaViiteId = viite.getId();
            tarkistaTaiteenala(taiteenala, kielet, validointi);
        } else if (perusteenOsa instanceof TaiteenalaVaihe vaihe) {
            tarkistaVaihe(vaihe, taiteenalaViiteId, kielet, validointi);
        }

        for (PerusteenOsaViite lapsi : viite.getLapset()) {
            tarkistaSisalto(lapsi, taiteenalaViiteId, kielet, validointi);
        }
    }

    private void tarkistaTaiteenala(Taiteenala taiteenala, Set<Kieli> kielet, Validointi validointi) {
        Map<String, String> virheellisetKielet = new HashMap<>();

        tarkistaNimi(TAITEENALA_VIRHE, taiteenala, taiteenala.getKoodi(), kielet, virheellisetKielet);
        tarkistaTekstipalanen(TAITEENALA_VIRHE, taiteenala.getTeksti(), kielet, virheellisetKielet);

        Stream.concat(
                        Stream.of(
                                taiteenala.getKasvatus(),
                                taiteenala.getYhteisetOpinnot(),
                                taiteenala.getTeemaopinnot(),
                                taiteenala.getAikuistenOpetus(),
                                taiteenala.getTyotavatOpetuksessa(),
                                taiteenala.getOppimisenArviointiOpetuksessa()),
                        Optional.ofNullable(taiteenala.getVapaatTekstit()).stream().flatMap(Collection::stream))
                .forEach(kappale -> tarkistaKevytTekstiKappale(TAITEENALA_VIRHE, kappale, kielet, virheellisetKielet));

        lisaaVirhe(TAITEENALA_VIRHE, taiteenala, taiteenala.getKoodi(), virheellisetKielet, validointi, null);
    }

    private void tarkistaVaihe(TaiteenalaVaihe vaihe, Long taiteenalaViiteId, Set<Kieli> kielet, Validointi validointi) {
        Map<String, String> virheellisetKielet = new HashMap<>();

        tarkistaNimi(VAIHE_VIRHE, vaihe, vaihe.getKoodi(), kielet, virheellisetKielet);
        tarkistaTekstipalanen(VAIHE_VIRHE, vaihe.getKuvaus(), kielet, virheellisetKielet);

        Optional.ofNullable(vaihe.getVapaatTekstit()).stream().flatMap(Collection::stream)
                .forEach(kappale -> tarkistaKevytTekstiKappale(VAIHE_VIRHE, kappale, kielet, virheellisetKielet));

        Optional.ofNullable(vaihe.getTavoitealueet()).stream().flatMap(Collection::stream)
                .forEach(tavoitealue -> tarkistaTavoitealue(tavoitealue, kielet, virheellisetKielet));

        lisaaVirhe(VAIHE_VIRHE, vaihe, vaihe.getKoodi(), virheellisetKielet, validointi, taiteenalaViiteId);
    }

    private void tarkistaTavoitealue(TavoiteAlue tavoitealue, Set<Kieli> kielet, Map<String, String> virheellisetKielet) {
        if (TavoiteAlueTyyppi.OTSIKKO.equals(tavoitealue.getTavoiteAlueTyyppi())) {
            tarkistaTekstipalanen(VAIHE_VIRHE, koodinNimi(tavoitealue.getOtsikko()), kielet, virheellisetKielet, true);
        }

        if (TavoiteAlueTyyppi.TAVOITESISALTOALUE.equals(tavoitealue.getTavoiteAlueTyyppi())) {
            tarkistaTekstipalanen(VAIHE_VIRHE, tavoitealue.getTavoitteidenJohdanto(), kielet, virheellisetKielet);

            for (Koodi tavoite : tavoitealue.getTavoitteet()) {
                tarkistaTekstipalanen(VAIHE_VIRHE, koodinNimi(tavoite), kielet, virheellisetKielet, true);
            }

            for (TekstiPalanen keskeinenSisaltoalue : tavoitealue.getKeskeisetSisaltoalueet()) {
                tarkistaTekstipalanen(VAIHE_VIRHE, keskeinenSisaltoalue, kielet, virheellisetKielet, true);
            }
        }
    }

    private void tarkistaNimi(String avain, PerusteenOsa perusteenOsa, Koodi koodi, Set<Kieli> kielet, Map<String, String> virheellisetKielet) {
        if (koodi == null) {
            tarkistaTekstipalanen(avain, perusteenOsa.getNimi(), kielet, virheellisetKielet, true);
        } else {
            tarkistaTekstipalanen(avain, perusteenOsa.getNimi(), kielet, virheellisetKielet);
        }
    }

    private void tarkistaKevytTekstiKappale(String avain, KevytTekstiKappale kappale, Set<Kieli> kielet, Map<String, String> virheellisetKielet) {
        if (kappale == null) {
            return;
        }

        tarkistaTekstipalanen(avain, kappale.getNimi(), kielet, virheellisetKielet);
        tarkistaTekstipalanen(avain, kappale.getTeksti(), kielet, virheellisetKielet);
    }

    private void lisaaVirhe(String avain, PerusteenOsa perusteenOsa, Koodi koodi, Map<String, String> virheellisetKielet, Validointi validointi, Long taiteenalaViiteId) {
        if (virheellisetKielet.isEmpty()) {
            return;
        }

        NavigationNodeDto node = new NavigableLokalisoituTekstiDto(perusteenOsa).getNavigationNode();
        if (node.getLabel() == null && koodi != null) {
            node.setLabel(Optional.ofNullable(koodinNimi(koodi)).map(nimi -> LokalisoituTekstiDto.of(nimi.getTeksti())).orElse(null));
        }
        node.meta("taiteenalaId", taiteenalaViiteId);

        validointi.virhe(avain, node);
    }

    private TekstiPalanen koodinNimi(Koodi koodi) {
        return Optional.ofNullable(koodi)
                .map(k -> mapper.map(k, KoodiDto.class))
                .map(KoodiDto::getNimi)
                .map(LokalisoituTekstiDto::getTekstit)
                .map(TekstiPalanen::of)
                .orElse(null);
    }

    @Override
    public boolean applicableKoulutustyyppi(KoulutusTyyppi tyyppi) {
        return KoulutusTyyppi.TPO.equals(tyyppi);
    }

    @Override
    public boolean applicableToteutus(KoulutustyyppiToteutus toteutus) {
        return KoulutustyyppiToteutus.TPO2026.equals(toteutus);
    }
}
