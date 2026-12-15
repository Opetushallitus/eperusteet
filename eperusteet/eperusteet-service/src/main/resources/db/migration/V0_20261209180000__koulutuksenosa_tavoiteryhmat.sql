create table koulutuksenosa_tavoiteryhma (
    id int8 not null,
    otsikko_id int8,
    primary key (id)
);

create table koulutuksenosa_tavoiteryhma_AUD (
    id int8 not null,
    REV int4 not null,
    REVTYPE int2,
    REVEND int4,
    otsikko_id int8,
    primary key (id, REV)
);

create table koulutuksenosa_tavoiteryhma_tavoitteet (
    tavoiteryhma_id int8 not null,
    tavoite_id int8 not null,
    tavoitteet_ORDER int4 not null,
    primary key (tavoiteryhma_id, tavoitteet_ORDER)
);

create table koulutuksenosa_tavoiteryhma_tavoitteet_AUD (
    REV int4 not null,
    tavoiteryhma_id int8 not null,
    tavoite_id int8 not null,
    tavoitteet_ORDER int4 not null,
    REVTYPE int2,
    REVEND int4,
    primary key (REV, tavoiteryhma_id, tavoite_id, tavoitteet_ORDER)
);

create table koulutuksenosa_tavoiteryhmat (
    koulutuksenosa_id int8 not null,
    tavoiteryhma_id int8 not null,
    tavoiteryhmat_ORDER int4 not null,
    primary key (koulutuksenosa_id, tavoiteryhmat_ORDER)
);

create table koulutuksenosa_tavoiteryhmat_AUD (
    REV int4 not null,
    koulutuksenosa_id int8 not null,
    tavoiteryhma_id int8 not null,
    tavoiteryhmat_ORDER int4 not null,
    REVTYPE int2,
    REVEND int4,
    primary key (REV, koulutuksenosa_id, tavoiteryhma_id, tavoiteryhmat_ORDER)
);

alter table koulutuksenosa_tavoiteryhma
    add constraint FK_koulutuksenosa_tavoiteryhma_otsikko
    foreign key (otsikko_id)
    references tekstipalanen;

alter table koulutuksenosa_tavoiteryhma_tavoitteet
    add constraint FK_koulutuksenosa_tavoiteryhma_tavoite
    foreign key (tavoite_id)
    references tekstipalanen;

alter table koulutuksenosa_tavoiteryhma_tavoitteet
    add constraint FK_koulutuksenosa_tavoiteryhma_tavoitteet_ryhma
    foreign key (tavoiteryhma_id)
    references koulutuksenosa_tavoiteryhma;

alter table koulutuksenosa_tavoiteryhmat
    add constraint FK_koulutuksenosa_tavoiteryhmat_osa
    foreign key (koulutuksenosa_id)
    references koulutuksenosa;

alter table koulutuksenosa_tavoiteryhmat
    add constraint FK_koulutuksenosa_tavoiteryhmat_ryhma
    foreign key (tavoiteryhma_id)
    references koulutuksenosa_tavoiteryhma;

alter table koulutuksenosa_tavoiteryhma_AUD
    add constraint FK_koulutuksenosa_tavoiteryhma_aud_rev
    foreign key (REV)
    references revinfo;

alter table koulutuksenosa_tavoiteryhma_AUD
    add constraint FK_koulutuksenosa_tavoiteryhma_aud_revend
    foreign key (REVEND)
    references revinfo;

alter table koulutuksenosa_tavoiteryhma_tavoitteet_AUD
    add constraint FK_koulutuksenosa_tavoiteryhma_tavoitteet_aud_rev
    foreign key (REV)
    references revinfo;

alter table koulutuksenosa_tavoiteryhma_tavoitteet_AUD
    add constraint FK_koulutuksenosa_tavoiteryhma_tavoitteet_aud_revend
    foreign key (REVEND)
    references revinfo;

alter table koulutuksenosa_tavoiteryhmat_AUD
    add constraint FK_koulutuksenosa_tavoiteryhmat_aud_rev
    foreign key (REV)
    references revinfo;

alter table koulutuksenosa_tavoiteryhmat_AUD
    add constraint FK_koulutuksenosa_tavoiteryhmat_aud_revend
    foreign key (REVEND)
    references revinfo;
