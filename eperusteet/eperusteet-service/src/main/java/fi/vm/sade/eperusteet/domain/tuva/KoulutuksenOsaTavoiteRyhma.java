package fi.vm.sade.eperusteet.domain.tuva;

import fi.vm.sade.eperusteet.domain.TekstiPalanen;
import fi.vm.sade.eperusteet.domain.validation.ValidHtml;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

@Entity
@Table(name = "koulutuksenosa_tavoiteryhma")
@Audited
@Getter
@Setter
@NoArgsConstructor
public class KoulutuksenOsaTavoiteRyhma implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ValidHtml(whitelist = ValidHtml.WhitelistType.MINIMAL)
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private TekstiPalanen otsikko;

    @OrderColumn
    @ValidHtml(whitelist = ValidHtml.WhitelistType.MINIMAL)
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(name = "koulutuksenosa_tavoiteryhma_tavoitteet",
            joinColumns = @JoinColumn(name = "tavoiteryhma_id"),
            inverseJoinColumns = @JoinColumn(name = "tavoite_id"))
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private List<TekstiPalanen> tavoitteet = new ArrayList<>();

    public KoulutuksenOsaTavoiteRyhma(KoulutuksenOsaTavoiteRyhma other) {
        this.otsikko = TekstiPalanen.of(other.getOtsikko());
        this.tavoitteet = other.getTavoitteet().stream()
                .map(TekstiPalanen::of)
                .collect(Collectors.toList());
    }

    public boolean structureEquals(KoulutuksenOsaTavoiteRyhma other) {
        return other != null
                && Objects.equals(getOtsikko(), other.getOtsikko())
                && Objects.equals(getTavoitteet(), other.getTavoitteet());
    }
}
