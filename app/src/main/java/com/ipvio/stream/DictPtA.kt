package com.ipvio.stream

val DictPtA = """
Playlist hinzufügen¦Adicionar playlist
Dauert nur ein paar Sekunden.¦Só leva alguns segundos.
Aus Zwischenablage einfügen¦Colar da área de transferência
Server (z. B. http://server.tld:8080)¦Servidor (ex.: http://server.tld:8080)
Benutzername¦Nome de usuário
Passwort¦Senha
Passwort verbergen¦Ocultar senha
Passwort anzeigen¦Mostrar senha
Backup-Server {#0} (optional)¦Servidor de backup {#0} (opcional)
+ Backup-Server¦+ Servidor de backup
Fällt der Server aus, wechselt die App von selbst zu einem Backup-Server. Anbieter nennen sie oft als weitere Server- oder DNS-Adressen; Benutzername und Passwort bleiben gleich.¦Se o servidor cair, o app muda sozinho para um servidor de backup. Os provedores costumam informar esses endereços como endereços extras de servidor ou DNS; o nome de usuário e a senha continuam os mesmos.
Backup-Server ungültig: Adresse wie http://server.tld:8080 eingeben.¦Servidor de backup inválido: digite um endereço como http://server.tld:8080.
Backup-Server¦Servidores de backup
Backup-Server: {#0}¦Servidores de backup: {#0}
Backup-Server speichern¦Salvar servidores de backup
Erreichbar¦Acessível
Nicht erreichbar seit {0}¦Inacessível desde {0}
Nicht erreichbar: {0}¦Inacessível: {0}
Hauptserver: {0}¦Servidor principal: {0}
Hinzufügen¦Adicionar
Abbrechen¦Cancelar
Teilliste (nur bestimmte Sender laden)¦Sublista (carregar só alguns canais)
Teilliste verwenden¦Usar sublista
Nur Einträge laden, die zum Filter passen. Spart Speicher und lädt große Playlists schneller.¦Carrega só os itens que combinam com o filtro. Economiza memória e carrega playlists grandes mais rápido.
Name der Teilliste (z. B. „UK Sender“ oder „4K-Filme“)¦Nome da sublista (ex.: “Canais UK” ou “Filmes 4K”)
Kategorie enthält¦A categoria contém
z. B. UK, Sport, News¦ex.: UK, Esporte, Notícias
Typ¦Tipo
Beliebig¦Qualquer
Live TV¦TV ao vivo
Filme¦Filmes
Serien¦Séries
Titel enthält¦O título contém
z. B. CNN, 4K, Bundesliga¦ex.: CNN, 4K, Bundesliga
Sprache¦Idioma
{#0} Sprachen¦{#0} idiomas
z. B. de, en, tr¦ex.: de, en, tr
Qualität¦Qualidade
HD¦HD
FHD¦FHD
4K¦4K
Logo¦Logo
Egal¦Qualquer
Mit Logo¦Com logo
Ohne Logo¦Sem logo
tvg-id¦tvg-id
Mit tvg-id¦Com tvg-id
Ohne tvg-id¦Sem tvg-id
Erwachsenen-Inhalte einschließen¦Incluir conteúdo adulto
Aus: Titel mit Erwachsenen-Kennzeichen werden nicht geladen.¦Desligado: títulos com marcação de adulto não são carregados.
Sublist / Teilliste (optional)¦Sublista (opcional)
Nur bestimmte Sender dieser Playlist auf den Fernseher laden.¦Carregar na TV só alguns canais desta playlist.
Name (z. B. „UK-Sender“)¦Nome (ex.: “Canais UK”)
Name der Teilliste¦Nome da sublista
Teillisten¦Sublistas
Nur bestimmte Sender pro Playlist laden¦Carregar só alguns canais por playlist
Aktive Teilliste:¦Sublista ativa:
Keine Teilliste (vollständige Playlist)¦Sem sublista (playlist completa)
Keine Teillisten¦Sem sublistas
Neue Teillisten legst du an, indem du bei „Playlist hinzufügen“ die Teilliste einschaltest, Felder ausfüllst und „Hinzufügen“ drückst. Sie werden dann hier aufgelistet und können aktiviert oder gelöscht werden.¦Para criar sublistas, ative a sublista em “Adicionar playlist”, preencha os campos e toque em “Adicionar”. Elas aparecem aqui e podem ser ativadas ou excluídas.
Alle¦Todos
Alle anzeigen¦Mostrar todos
Neu hinzugefügt¦Adicionados recentemente
Beliebtheit¦Popularidade
Playlist¦Playlist
vor 1990¦antes de 1990
{#0} Titel¦{#0} títulos
{0} werden geladen … {#1} / {#2}¦Carregando {0} … {#1} / {#2}
{0} laden … {#1}/{#2}¦Carregando {0} … {#1}/{#2}
Metadaten¦Metadados
Länder¦Países
Zurück = Filter¦Voltar = Filtros
Sortierung¦Ordenação
Rating¦Avaliação
Jahr¦Ano
Genre¦Gênero
Kategorie¦Categoria
Land¦País
Zurücksetzen¦Redefinir
Raster¦Grade
Kino¦Cinema
Ansicht¦Visualização
Keine Treffer – Filter zurücksetzen.¦Sem resultados – redefina os filtros.
Liste¦Lista
Besetzung¦Elenco
Regie¦Direção
Erstellt von¦Criado por
Schauspiel¦Atuação
Drehbuch¦Roteiro
geboren {0}¦nascido em {0}
Weniger¦Menos
Mehr lesen¦Ler mais
Infos konnten nicht geladen werden.¦Não foi possível carregar as informações.
Keine Titel in deiner Playlist¦Nenhum título na sua playlist
In deiner Playlist¦Na sua playlist
{#0} weitere Titel dieser Person sind nicht in deiner Playlist.¦{#0} outros títulos desta pessoa não estão na sua playlist.
Lade …¦Carregando …
Zuletzt geschaut¦Vistos recentemente
Meine Liste¦Minha lista
In Meiner Liste¦Na minha lista
Filter¦Filtros
Standard¦Padrão
Kacheln¦Blocos
{#0} Kategorien¦{#0} categorias
Kategorien¦Categorias
Sonstige¦Outros
Anime¦Anime
Animation¦Animação
Film¦Filme
{#0} Staffel(n)¦{#0} temporada(s)
{#0} Min¦{#0} min
bei {#0} Min¦aos {#0} min
TMDB antwortet mit Fehler {#0}¦O TMDB retornou o erro {#0}
Keine Verbindung zu TMDB ({0})¦Sem conexão com o TMDB ({0})
Besetzung nicht lesbar ({0})¦Não foi possível ler o elenco ({0})
Besetzung nicht verfügbar: {0}¦Elenco indisponível: {0}
Keine App zum Öffnen des Trailers gefunden¦Nenhum app encontrado para abrir o trailer
Externer Player¦Player externo
Kein externer Player installiert (z. B. VLC)¦Nenhum player externo instalado (ex.: VLC)
Keine Beschreibung gefunden.¦Nenhuma descrição encontrada.
Tipp: TMDB-Schlüssel in secrets.properties eintragen, dann erscheinen hier Beschreibung, Cover und Bewertungen.¦Dica: adicione sua chave do TMDB em secrets.properties para ver descrição, capa e avaliações aqui.
Fortsetzen {0}¦Continuar {0}
Von vorn¦Do início
Abspielen¦Reproduzir
Trailer¦Trailer
Extern¦Externo
Automatisch (beste)¦Automático (melhor)
Qualität¦Qualidade
Automatisch¦Automático
Sprache¦Idioma
Quelle¦Fonte
gilt für alle Folgen¦vale para todos os episódios
Staffeln¦Temporadas
Staffel {#0}¦Temporada {#0}
Episoden¦Episódios
lade Infos …¦carregando informações …
Links/Rechts = Staffel wechseln¦Esquerda/Direita = trocar de temporada
Ähnliche Titel in deiner Playlist¦Títulos parecidos na sua playlist
Dieses Produkt verwendet die TMDB-API, wird aber nicht von TMDB unterstützt oder zertifiziert.¦Este produto usa a API do TMDB, mas não é endossado nem certificado pelo TMDB.
Raster anpassen¦Ajustar grade
Spalten¦Colunas
Zeilen¦Linhas
Die Ansicht dahinter ändert sich sofort. Zurück schließt.¦A visualização atrás muda na hora. Voltar fecha.
Keine EPG-Adresse gefunden¦Nenhum endereço de EPG encontrado
Playlist enthält keine Sender-IDs (tvg-id)¦A playlist não contém IDs de canais (tvg-id)
Keine Programmdaten erhalten ({0})¦Nenhum dado de programação recebido ({0})
Geladen: {#0} Sender mit Programm¦Carregado: {#0} canais com programação
Noch nicht geladen¦Ainda não carregado
Wird geladen …¦Carregando …
Intro überspringen¦Pular intro
Rückblick überspringen¦Pular resumo
Abspann überspringen¦Pular créditos
Titel-Infos¦Informações do título
Cover, Beschreibungen, Bewertungen¦Capas, descrições, avaliações
Schauspieler, Regie, ähnliche Titel¦Atores, direção, títulos parecidos
Playlist-Zwischenspeicher¦Cache da playlist
Schneller Start ohne Wartezeit¦Início rápido sem espera
Bilder¦Imagens
Zwischengespeicherte Cover und Hintergründe¦Capas e planos de fundo em cache
In dieser Kategorie suchen…¦Buscar nesta categoria…
"""
