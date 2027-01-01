-- Données d'exemple, chargées uniquement avec le profil "dev".
insert into product (name, slug, description, category_id, availability, status, icon)
select d.name, d.slug, d.description, c.id, d.availability, d.status, d.icon
from (values
    ('Ordinateur portable 14 pouces', 'ordinateur-portable-14-pouces', 'Un poste mobile pour le bureau et les déplacements, préparé avec vos logiciels avant la livraison.', 'ordinateurs-et-accessoires', 'IN_STOCK', 'PUBLISHED', 'portable'),
    ('Écran 24 pouces', 'ecran-24-pouces', 'Un second espace d''affichage pour travailler sur plusieurs documents à la fois.', 'ordinateurs-et-accessoires', 'IN_STOCK', 'PUBLISHED', 'ecran'),
    ('Imprimante multifonction', 'imprimante-multifonction', 'Impression, copie et numérisation partagées sur le réseau de l''entreprise.', 'bureautique-et-multimedia', 'IN_STOCK', 'PUBLISHED', 'imprimante'),
    ('Commutateur réseau 24 ports', 'commutateur-reseau-24-ports', 'Relie les postes, imprimantes et points d''accès d''un même site. Nos techniciens le configurent et l''installent dans votre baie.', 'reseaux-et-serveurs', 'IN_STOCK', 'PUBLISHED', 'commutateur'),
    ('Serveur d''entreprise', 'serveur-d-entreprise', 'Centralise vos fichiers, vos applications et vos sauvegardes.', 'reseaux-et-serveurs', 'ON_ORDER', 'PUBLISHED', 'serveur'),
    ('Caméra de surveillance extérieure', 'camera-de-surveillance-exterieure', 'Surveille les accès et les abords de vos locaux, consultable à distance.', 'telesurveillance', 'ON_ORDER', 'PUBLISHED', 'camera'),
    ('Lecteur de badge', 'lecteur-de-badge', 'Autorise l''entrée par badge et conserve l''historique des passages.', 'controle-d-acces', 'ON_ORDER', 'PUBLISHED', 'lecteur'),
    ('Vidéoprojecteur', 'videoprojecteur', 'Projection pour salles de réunion et de formation, installation au plafond possible.', 'materiel-de-conference', 'IN_STOCK', 'PUBLISHED', 'projecteur'),
    ('Microphone de conférence', 'microphone-de-conference', 'Capte toutes les voix autour de la table pendant vos réunions à distance.', 'materiel-de-conference', 'IN_STOCK', 'PUBLISHED', 'micro'),
    ('Logiciel de gestion', 'logiciel-de-gestion', 'Suivi des ventes, des stocks et des clients dans un seul outil.', 'logiciels', 'ON_ORDER', 'DRAFT', 'logiciel')
) as d (name, slug, description, category_slug, availability, status, icon)
join category c on c.slug = d.category_slug
on conflict (slug) do nothing;

insert into product_spec (product_id, position, label, spec_value)
select p.id, s.position, s.label, s.spec_value
from (values (0, 'Ports', '24 ports'), (1, 'Installation', 'Proposée sur devis')) as s (position, label, spec_value)
join product p on p.slug = 'commutateur-reseau-24-ports'
on conflict do nothing;
