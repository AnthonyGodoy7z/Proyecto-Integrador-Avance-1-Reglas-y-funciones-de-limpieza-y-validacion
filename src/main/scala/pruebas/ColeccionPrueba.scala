import models.*

/** Colección de prueba (PFR-02): 16 registros copiados de pi_movies_complete.csv.
  * Las mismas filas están en data/muestra_pi_movies.csv.
  * El título se copia con su relleno de espacios original; el resto de campos sin relleno.
  */
object ColeccionPrueba {
  val filas: List[Fila] = List(
    Fila(
      id = """173865""",
      title = """Esa ja Vesa – auringonlaskun ratsastajat                                """,
      releaseDate = """1994-11-10""",
      budget = """3120375""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """""",
      genres = """[]""",
      cast = """[{'cast_id': 1, 'character': 'Vesa Rajala', 'credit_id': '52fe4d3ec3a36847f825653d', 'gender': 0, 'id': 125587, 'name': 'Santeri Kinnunen', 'order': 0, 'profile_path': '/jt5NqtiCWh0QXhNJkVzXsKYyfc2.jpg'}, {'cast_id': 2, 'character': 'Esa Haanpää', 'credit_id': '52fe4d3ec3a36847f8256541', 'gender': 0, 'id': 93566, 'name': 'Juha Veijonen', 'order': 1, 'profile_path': '/hTeI5fjMU1n1Z64gQT44UzOeArh.jpg'}, {'cast_id': 3, 'character': 'Sanna Rajala', 'credit_id': '52fe4d3ec3a36847f8256545', 'gender': 0, 'id': 110760, 'name': 'Aino Seppo', 'order': 2, 'profile_path': None}]""",
      ratings = """[{"userId":152023,"rating":3.0,"timestamp":1497103404},{"userId":154087,"rating":4.5,"timestamp":1496885639}]"""
    ),
    Fila(
      id = """163042""",
      title = """Orange Love                                                             """,
      releaseDate = """2007-05-19""",
      budget = """3000000""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """http://www.orangelovethemovie.com""",
      genres = """[{'id': 18, 'name': 'Drama'}, {'id': 10749, 'name': 'Romance'}]""",
      cast = """[{'cast_id': 2, 'character': 'Katya', 'credit_id': '52fe4c62c3a36847f822b781', 'gender': 0, 'id': 1174771, 'name': 'Olga Makeeva', 'order': 0, 'profile_path': None}, {'cast_id': 3, 'character': 'Roma', 'credit_id': '550abb28c3a3681db20010c0', 'gender': 0, 'id': 101433, 'name': 'Aleksey Chadov', 'order': 1, 'profile_path': '/gNFTXlQktHLMMxxW4Ed0VT91Vlx.jpg'}]""",
      ratings = """[{"userId":45811,"rating":3.0,"timestamp":1476041374},{"userId":178373,"rating":3.0,"timestamp":1472142823}]"""
    ),
    Fila(
      id = """131822""",
      title = """Kuningas Litmanen                                                       """,
      releaseDate = """2012-09-28""",
      budget = """431274""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """""",
      genres = """[]""",
      cast = """[{'cast_id': 4, 'character': 'Himself', 'credit_id': '52fe4b80c3a368484e18bf53', 'gender': 0, 'id': 1093735, 'name': 'Jari Litmanen', 'order': 0, 'profile_path': None}]""",
      ratings = """[{"userId":217375,"rating":4.0,"timestamp":1428228731},{"userId":218529,"rating":2.5,"timestamp":1442510936}]"""
    ),
    Fila(
      id = """117618""",
      title = """The Guest House                                                         """,
      releaseDate = """2012-06-18""",
      budget = """250000""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """http://wolfereleasing.com/info/title/guest-house-the/""",
      genres = """[{'id': 10749, 'name': 'Romance'}]""",
      cast = """[{'cast_id': 3, 'character': 'Rachel', 'credit_id': '52fe4bbac3a36847f82117f5', 'gender': 0, 'id': 1065754, 'name': 'ruth reynolds', 'order': 0, 'profile_path': None}, {'cast_id': 4, 'character': 'Amy', 'credit_id': '52fe4bbac3a36847f82117f9', 'gender': 0, 'id': 1065755, 'name': 'Madeline Merrit', 'order': 1, 'profile_path': None}, {'cast_id': 5, 'character': 'Frank', 'credit_id': '52fe4bbac3a36847f82117fd', 'gender': 2, 'id': 180066, 'name': 'Tom McCafferty', 'order': 2, 'profile_path': None}, {'cast_id': 6, 'character': 'Jason', 'credit_id': '52fe4bbac3a36847f8211801', 'gender': 0, 'id': 89560, 'name': 'Jake Parker', 'order': 3, 'profile_path': None}]""",
      ratings = """[{"userId":43463,"rating":3.5,"timestamp":1417270150},{"userId":45811,"rating":3.5,"timestamp":1465648876},{"userId":170971,"rating":4.0,"timestamp":1483323809}]"""
    ),
    Fila(
      id = """164753""",
      title = """Pumping Iron II: The Women                                              """,
      releaseDate = """1985-05-03""",
      budget = """0""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """{'id': 245129, 'name': 'Pumping Iron Collection', 'poster_path': '/eqGCZfslyfzJgzBGG9BmJHEiLdN.jpg', 'backdrop_path': '/5hEdn0wwFH9r87ocRxaoUOGd1F3.jpg'}""",
      homepage = """""",
      genres = """[{'id': 99, 'name': 'Documentary'}]""",
      cast = """[]""",
      ratings = """[{"userId":109197,"rating":4.5,"timestamp":1475655662},{"userId":186783,"rating":2.0,"timestamp":1489862782}]"""
    ),
    Fila(
      id = """114922""",
      title = """Scrambled Beer                                                          """,
      releaseDate = """2007-03-10""",
      budget = """250""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """""",
      genres = """[{'id': 35, 'name': 'Comedy'}, {'id': 10769, 'name': 'Foreign'}]""",
      cast = """[{'cast_id': 2, 'character': 'Vladimir', 'credit_id': '52fe4b5bc3a36847f81ffef9', 'gender': 2, 'id': 296274, 'name': 'Diego Muñoz', 'order': 0, 'profile_path': '/aEgljOKD7xwfhJKnzpWBaamar1z.jpg'}, {'cast_id': 3, 'character': 'Jorge', 'credit_id': '52fe4b5bc3a36847f81ffefd', 'gender': 2, 'id': 963911, 'name': 'Nicolás Saavedra', 'order': 1, 'profile_path': None}, {'cast_id': 4, 'character': 'Rocio', 'credit_id': '52fe4b5cc3a36847f81fff01', 'gender': 1, 'id': 962031, 'name': 'Javiera Díaz de Valdés', 'order': 2, 'profile_path': None}, {'cast_id': 5, 'character': 'Fedora', 'credit_id': '52fe4b5cc3a36847f81fff05', 'gender': 0, 'id': 1040061, 'name': 'Manuela Martelli', 'order': 3, 'profile_path': '/dVoOxx07AIqGfKupk92ecPqPRbx.jpg'}]""",
      ratings = """{"userId":4450,"rating":3.0,"timestamp":1413031928}"""
    ),
    Fila(
      id = """173433""",
      title = """Holes in My Shoes                                                       """,
      releaseDate = """""",
      budget = """0""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """""",
      genres = """[]""",
      cast = """[{'cast_id': 1, 'character': '', 'credit_id': '52fe4d32c3a36847f82540a1', 'gender': 0, 'id': 1156681, 'name': 'Jack Beers', 'order': 0, 'profile_path': None}]""",
      ratings = """{"userId":135420,"rating":3.5,"timestamp":1496180472}"""
    ),
    Fila(
      id = """118013""",
      title = """Endeavour                                                               """,
      releaseDate = """""",
      budget = """0""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """""",
      genres = """[]""",
      cast = """[]""",
      ratings = """{"userId":150921,"rating":3.0,"timestamp":1496864124}"""
    ),
    Fila(
      id = """106136""",
      title = """From Above                                                              """,
      releaseDate = """2014-02-03""",
      budget = """0""",
      status = """Post Pro""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """http://fromabovemovie.com/""",
      genres = """[{'id': 10749, 'name': 'Romance'}, {'id': 18, 'name': 'Drama'}]""",
      cast = """[{'cast_id': 1, 'character': 'William Ward', 'credit_id': '52fe4a61c3a36847f81ca82d', 'gender': 2, 'id': 2047, 'name': 'Danny Glover', 'order': 0, 'profile_path': '/jSNTEnm0Sxm8FRtoBfJmhmQyozH.jpg'}, {'cast_id': 2, 'character': 'Mr. Mountain', 'credit_id': '52fe4a61c3a36847f81ca831', 'gender': 2, 'id': 6804, 'name': 'Graham Greene', 'order': 1, 'profile_path': '/2FxWI8Lv5Y2Qx0rxIynULlxLiF2.jpg'}, {'cast_id': 3, 'character': 'Molly', 'credit_id': '52fe4a61c3a36847f81ca835', 'gender': 1, 'id': 120248, 'name': 'Ashley Bell', 'order': 2, 'profile_path': '/ivdMfWaxmheu9Omd8vVV9ZRpsCJ.jpg'}, {'cast_id': 4, 'character': 'Venus', 'credit_id': '52fe4a61c3a36847f81ca839', 'gender': 0, 'id': 1039632, 'name': 'Chelsea Ricketts', 'order': 3, 'profile_path': '/xNffAumn8nf6cQofmAYNwn99iFa.jpg'}, {'cast_id': 5, 'character': 'Mr. Shelton', 'credit_id': '52fe4a61c3a36847f81ca83d', 'gender': 2, 'id': 91725, 'name': 'Clayton Rohner', 'order': 4, 'profile_path': '/uVLfEz3oE6VF2VG8YpcjjP4wa5M.jpg'}, {'cast_id': 6, 'character': 'Ashley Bell', 'credit_id': '52fe4a61c3a36847f81ca841', 'gender': 1, 'id': 590308, 'name': 'Brina Palencia', 'order': 5, 'profile_path': '/8LJoSjOGIG0zjBB4fiCiSZo9ucE.jpg'}, {'cast_id': 7, 'character': 'Nyc theater girl', 'credit_id': '52fe4a61c3a36847f81ca845', 'gender': 0, 'id': 1039677, 'name': 'Katy Corlis', 'order': 6, 'profile_path': None}, {'cast_id': 8, 'character': 'Nezuni Redhawk', 'credit_id': '52fe4a61c3a36847f81ca849', 'gender': 2, 'id': 1039678, 'name': 'David Midthunder', 'order': 7, 'profile_path': '/f0piRndy8kXPUh4onNoNNoeIO9u.jpg'}, {'cast_id': 9, 'character': 'Miss Rowley', 'credit_id': '52fe4a61c3a36847f81ca84d', 'gender': 0, 'id': 1039679, 'name': 'Stephanie Young', 'order': 8, 'profile_path': None}, {'cast_id': 10, 'character': 'Shakespeare Auditionee', 'credit_id': '52fe4a61c3a36847f81ca851', 'gender': 0, 'id': 1039680, 'name': 'Britanni Johnson', 'order': 9, 'profile_path': '/hUwMmgVBaXDFy7VkkWtdfky7e67.jpg'}]""",
      ratings = """{"userId":177150,"rating":1.0,"timestamp":1385056175}"""
    ),
    Fila(
      id = """103751""",
      title = """Täällä Pohjantähden alla II                                             """,
      releaseDate = """2010-09-24""",
      budget = """0""",
      status = """""",
      adult = """False""",
      belongsToCollection = """{'id': 463068, 'name': 'Täällä Pohjantähden alla (Timo Koivusalo)', 'poster_path': None, 'backdrop_path': None}""",
      homepage = """""",
      genres = """[]""",
      cast = """[{'cast_id': 4, 'character': 'Akseli Koskela', 'credit_id': '52fe4a25c3a36847f81bcc87', 'gender': 2, 'id': 16778, 'name': 'Ilkka Koivula', 'order': 0, 'profile_path': '/aeuTnYnfKVvQXP2mIVBKvlFK9NX.jpg'}, {'cast_id': 5, 'character': 'Elina Koskela', 'credit_id': '52fe4a25c3a36847f81bcc8b', 'gender': 0, 'id': 125624, 'name': 'Vera Kiiskinen', 'order': 1, 'profile_path': '/zuAXyWgv81gnj5wGpisH2iuyT9n.jpg'}, {'cast_id': 6, 'character': 'Jussi Koskela', 'credit_id': '52fe4a25c3a36847f81bcc8f', 'gender': 0, 'id': 125625, 'name': 'Risto Tuorila', 'order': 2, 'profile_path': '/kSqOkAHnmNJrQ4tTnvcPAySl4J1.jpg'}, {'cast_id': 7, 'character': 'Lauri Salpakari', 'credit_id': '52fe4a25c3a36847f81bcc93', 'gender': 2, 'id': 124285, 'name': 'Hannu-Pekka Björkman', 'order': 3, 'profile_path': '/6gHHzIqSGCQdoaWy85ZKDjxDpRz.jpg'}]""",
      ratings = """[{"userId":114972,"rating":2.0,"timestamp":1501792344},{"userId":242978,"rating":3.5,"timestamp":1499019764},{"userId":8287,"rating":4.5,"timestamp":1460805910},{"userId":19786,"rating":4.0,"timestamp":1397278347},{"userId":167355,"rating":4.0,"timestamp":1374629035},{"userId":230894,"rating":4.0,"timestamp":1375338636},{"userId":27047,"rating":4.5,"timestamp":1387554341},{"userId":45811,"rating":3.5,"timestamp":1450163707},{"userId":228291,"rating":3.5,"timestamp":1390569345},{"userId":110487,"rating":5.0,"timestamp":1459475942},{"userId":251298,"rating":2.5,"timestamp":1403578468},{"userId":257255,"rating":3.0,"timestamp":1390317287},{"userId":258955,"rating":5.0,"timestamp":1500755170},{"userId":235837,"rating":4.0,"timestamp":1417486373},{"userId":236644,"rating":2.5,"timestamp":1458403191},{"userId":237303,"rating":3.5,"timestamp":1478184723},{"userId":179828,"rating":5.0,"timestamp":1457199059},{"userId":180619,"rating":4.0,"timestamp":1407165115}]"""
    ),
    Fila(
      id = """176037""",
      title = """Supermarket                                                             """,
      releaseDate = """2012-12-28""",
      budget = """0""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """""",
      genres = """[{'id': 53, 'name': 'Thriller'}]""",
      cast = """[]""",
      ratings = """{"userId":16567,"rating":2.0,"timestamp":1501192110}"""
    ),
    Fila(
      id = """176037""",
      title = """Supermarket                                                             """,
      releaseDate = """2012-12-28""",
      budget = """0""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """""",
      genres = """[{'id': 53, 'name': 'Thriller'}]""",
      cast = """[]""",
      ratings = """{"userId":16567,"rating":2.0,"timestamp":1501192110}"""
    ),
    Fila(
      id = """25843""",
      title = """Karas: The Prophecy                                                     """,
      releaseDate = """2005-05-25""",
      budget = """0""",
      status = """Released""",
      adult = """False""",
      belongsToCollection = """{'id': 201689, 'name': 'Karas The Collection', 'poster_path': '/g8jDUW4hiuwZTmRlJ2a6GYzYUSt.jpg', 'backdrop_path': '/vi79DZQm7FBNMTImNN0o0OjntH4.jpg'}""",
      homepage = """http://karas.manga.com/""",
      genres = """[{'id': 14, 'name': 'Fantasy'}, {'id': 16, 'name': 'Animation'}, {'id': 878, 'name': 'Science Fiction'}, {'id': 10769, 'name': 'Foreign'}, {'id': 28, 'name': 'Actio""",
      cast = """[{'cast_id': 1, 'character': 'Suiko', 'credit_id': '52fe44dfc3a368484e03bcdb', 'gender': 0, 'id': 94246, 'name': 'Keith Burgess', 'order': 0, 'profile_path': None}, {'cast_id': 2, 'character': 'Ikeda', 'credit_id': '52fe44dfc3a368484e03bcdf', 'gender': 0, 'id': 94247, 'name': 'Doug Erholtz', 'order': 1, 'profile_path': None}]""",
      ratings = """[{"userId":243252,"rating":3.0,"timestamp":1290375443},{"userId":8659,"rating":3.0,"timestamp":1290469016},{"userId":181798,"rating":2.5,"timestamp":1487464987}]"""
    ),
    Fila(
      id = """169158""",
      title = """Standoff                                                                """,
      releaseDate = """1998-01-11""",
      budget = """0""",
      status = """Released""",
      adult = """True""",
      belongsToCollection = """""",
      homepage = """http://www.imdb.com/title/tt0119931/""",
      genres = """[{'id': 80, 'name': 'Crime'}]""",
      cast = """[{'cast_id': 1, 'character': 'Agent Jamie Doolin', 'credit_id': '52fe4cdcc3a36847f8242041', 'gender': 2, 'id': 2692, 'name': 'Robert Sean Leonard', 'order': 0, 'profile_path': '/90xoBVpR2LzaFdo83KmcxjXR7Dg.jpg'}, {'cast_id': 2, 'character': "Agent Ty 'Bama' Jones", 'credit_id': '52fe4cdcc3a36847f8242045', 'gender': 2, 'id': 352, 'name': 'Dennis Haysbert', 'order': 1, 'profile_path': '/mn5Nc5Q31GslpVVWs8p41W4TBma.jpg'}, {'cast_id': 5, 'character': 'Mary', 'credit_id': '52fe4cdcc3a36847f8242055', 'gender': 1, 'id': 57395, 'name': 'Natasha Henstridge', 'order': 2, 'profile_path': '/z0gm11WfolcmUUGDsTusUZsR60Y.jpg'}, {'cast_id': 6, 'character': 'Freebie', 'credit_id': '52fe4cdcc3a36847f8242059', 'gender': 1, 'id': 39596, 'name': 'Tricia Vessey', 'order': 3, 'profile_path': '/vl77CQdNlB60ANfmjI7qzXIIf53.jpg'}, {'cast_id': 7, 'character': 'Agent Hank McGill', 'credit_id': '52fe4cdcc3a36847f824205d', 'gender': 2, 'id': 85142, 'name': 'Paul Ben-Victor', 'order': 4, 'profile_path': '/80xWsGSGwTektmHd9xcPdqeOmlI.jpg'}, {'cast_id': 8, 'character': 'Agent Zeke Clayton', 'credit_id': '52fe4cdcc3a36847f8242061', 'gender': 2, 'id': 30613, 'name': 'Keith Carradine', 'order': 5, 'profile_path': '/b2GbGSrgb6twTdjfvUK4y0WrIjx.jpg'}, {'cast_id': 9, 'character': 'Ranger Barry', 'credit_id': '52fe4cdcc3a36847f8242065', 'gender': 2, 'id': 102715, 'name': 'Paul Scherrer', 'order': 6, 'profile_path': None}]""",
      ratings = """{"userId":45811,"rating":3.0,"timestamp":1497376305}"""
    ),
    Fila(
      id = """108869""",
      title = """""",
      releaseDate = """""",
      budget = """0""",
      status = """""",
      adult = """False""",
      belongsToCollection = """""",
      homepage = """""",
      genres = """[{'id': 18, 'name': 'Drama'}]""",
      cast = """""",
      ratings = """"""
    ),
    Fila(
      id = """1963-07-31""",
      title = """""",
      releaseDate = """2""",
      budget = """/tZHAOsHoE8GymqT7FF1yA29NYiS.jpg""",
      status = """[{"userId":251197,"rating":1.0,"timestamp":1391675766},{"userId":128539,"rating":4.5,"timestamp":1452359571},{"userId":65876,"rating":1.0,"timestamp":1393122005}]""",
      adult = """It turns out that Julian pulled off a real estate scam and took off with the money. Carrie is obsessed with her brother. Her jealousy of Lily pushes her to discover the shady land deal for herself and she does everything she can to wreck their marriage.""",
      belongsToCollection = """0.925414""",
      homepage = """[{'iso_3166_1': 'US', 'name': 'United States of America'}]""",
      genres = """[{'name': 'The Mirisch Corporation', 'id': 219}, {'name': 'Meadway-Claude Productions Company', 'id': 13993}]""",
      cast = """""",
      ratings = """"""
    )
  )
}
