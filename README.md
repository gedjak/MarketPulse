# MarketPulse

Programėlės idėja – suteikti galimybę vartotojui susikurti stebimų akcijų sąrašą ir patogiai sekti jų kainas bei pokyčius.

## Programėlės funkcijos

- Akcijų paieška pagal įmonės pavadinimą arba akcijos simbolį.
- Akcijų pridėjimas į stebimų akcijų sąrašą ir pašalinimas iš jo.
- Akcijų kainų ir dienos pokyčių procentais rodymas.
- Rankinis akcijų kainų atnaujinimas.
- Stebimų akcijų išsaugojimas, kad sąrašas išliktų uždarius programėlę.
- Akcijų katalogo atsisiuntimas ir saugojimas lokaliai įrenginyje.
- Garsinis signalas pridėjus naują akciją.

## Naudotos technologijos

- **Kotlin** – programavimo kalba.
- **Jetpack Compose** – vartotojo sąsajai kurti.
- **Room Database** – duomenų saugojimui įrenginyje.
- **Retrofit** – duomenų gavimui panaudortas API.
- **Twelve Data API** – akcijų informacijai ir kainoms gauti.
- **MediaPlayer** – garsiniam signalui atkurti.

## Kaip paleisti programėlę

1. Atsisiųsti projektą iš „GitHub“ arba jį klonuoti.
2. Atidaryti projektą naudojant „Android Studio“.
3. Užsiregistruoti [Twelve Data](https://twelvedata.com) ir gauti nemokamą API raktą.
4. Projekto pagrindiniame aplanke esančiame `local.properties` faile pridėti eilutę:
   
PVZ:
TWELVE_DATA_API_KEY=123456789

5. Paleisti programėlę naudojant „Android“ emuliatorių arba telefoną.

API raktas į projektą neįtrauktas, todėl norint gauti akcijų informaciją reikia naudoti savo raktą.

## Papildoma informacija

Pirmą kartą paleidus programėlę, atsisiunčiamas akcijų katalogas ir išsaugomas vietinėje duomenų bazėje. Vėliau akcijų paieška vyksta lokaliai, todėl jai nereikia interneto ryšio.

Akcijų kainoms atnaujinti interneto ryšys vis tiek reikalingas. Šiuo metu akcijų katalogas automatiškai neatnaujinamas.

## Apie projektą

Kurdamas šią programėlę praktiškai susipažinau su „Android“ vartotojo sąsajos kūrimu, duomenų bazėmis, API užklausomis, resursų naudojimu ir multimedijos funkcijomis.

Programėlė dar gali būti tobulinama, tačiau pagrindinės numatytos funkcijos jau veikia.

**Autorius:** Gediminas Jakubauskas
