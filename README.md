# Xat Segur amb RSA - Projecte NF3

Aquest és el projecte del mòdul NF3 de Criptografia i Java.

És un xat client-servidor on els missatges van xifrats amb RSA, és a dir, amb xifrat asimètric. El servidor pot gestionar diversos clients alhora.

## Què necessites

- Java JDK 8 o superior
- IntelliJ IDEA, o l'IDE que facis servir

## Com executar-ho

### 1. Obtenir el projecte

Descarrega els fitxers i obre la carpeta `XatSegur` a IntelliJ IDEA.

### 2. Configurar IntelliJ per poder obrir diversos clients

Si vols obrir més d'un client alhora, que és la gràcia del xat, has de fer això:

1. Ves a **Run → Edit Configurations**
2. Selecciona `ClientXat` a l'esquerra
3. Clica **Modify options**
4. Marca **Allow multiple instances**
5. Clica **Apply** i després **OK**

Si no fas això, només podràs obrir un client i no podràs provar correctament el xat entre diversos usuaris.

### 3. Iniciar el servidor

1. Obre `ServidorXat.java`
2. Clica la fletxa verda del `main`
3. Selecciona **Run**

Hauries de veure això a la consola:


    SERVIDOR DE XAT SEGUR INICIAT
    Port: 8888
    Esperant clients...
=========================================== 

Si el firewall de Windows et salta, dona-li a **Permitir acceso**.

Deixa el servidor obert, no el tanquis.

### 4. Iniciar el primer client

1. Obre `ClientXat.java`
2. Clica la fletxa verda del `main`
3. Selecciona **Run**

Veuràs:


    CONNECTAT AL XAT SEGUR!
    Escriu missatges i prem Enter per enviar
    Escriu 'sortir' per desconnectar-te
=========================================== 

### 5. Iniciar el segon client

Torna a fer el mateix:

1. Ves a `ClientXat.java`
2. Clica la fletxa verda
3. Selecciona **Run**

Si IntelliJ et pregunta si vols aturar l'altre client, digues que no i selecciona **Run**.

Ara tindràs tres pestanyes a la consola de baix:

- `ServidorXat` → el servidor
- `ClientXat` → primer client
- `ClientXat (1)` → segon client

### 6. Provar el xat

1. Clica a la pestanya del primer client, `ClientXat`
2. Escriu un missatge i prem Enter
3. Ves a la pestanya del segon client, `ClientXat (1)`
4. Hauries de veure el missatge rebut

Per sortir d'un client, escriu:


text sortir``` 

I prem Enter.

Per tancar el servidor, clica el quadrat vermell de parar l'execució.

## Com funciona

### Què fa cada fitxer

- **CryptoUtils.java**  
  Conté les funcions de xifrat i desxifrat RSA, i també la conversió a Base64.

- **ServidorXat.java**  
  És el servidor que accepta clients i reenvia els missatges.

- **ClientXat.java**  
  És el client que es connecta al servidor i permet enviar i rebre missatges.

### El xifrat pas a pas

1. El servidor s'inicia i genera un parell de claus RSA:
   - clau pública
   - clau privada

2. Quan un client es connecta, genera el seu propi parell de claus.

3. Es fan l'intercanvi de claus públiques:
   - el servidor envia la seva clau pública al client
   - el client envia la seva clau pública al servidor

4. Quan un client envia un missatge:
   - agafa el missatge escrit
   - el xifra amb la clau pública del servidor
   - l'envia al servidor ja xifrat

5. El servidor rep el missatge:
   - el desxifra amb la seva clau privada
   - mira quins altres clients hi ha connectats
   - per cada client, xifra el missatge amb la clau pública d'aquell client
   - envia el missatge xifrat a cadascun

6. Cada client rep el missatge xifrat i el desxifra amb la seva pròpia clau privada.

D'aquesta manera, el missatge sempre viatja xifrat per la xarxa.

## Per què RSA?

RSA és un sistema de clau asimètrica. Això vol dir que fa servir dues claus diferents:

- **Clau pública:** la pot tenir tothom i serveix per xifrar.
- **Clau privada:** només la té el propietari i serveix per desxifrar.

Aquest sistema és el que es treballa a la NF3.

## Algorismes utilitzats

- RSA de 2048 bits per al xifrat asimètric
- Mode ECB
- Padding PKCS1Padding
- Base64 per codificar els bytes i poder enviar-los com a text

## Estructura del projecte


text XatSegur/ └── src/ └── xatsegur/ ├── CryptoUtils.java ├── ServidorXat.java └── ClientXat.java``` 

## Coses que es podrien millorar

- Fer que el servidor no pugui llegir els missatges, és a dir, aplicar xifrat extrem a extrem.
- Posar noms d'usuari.
- Fer una finestra gràfica en comptes d'utilitzar la consola.
- Guardar els missatges en algun lloc.
- Fer servir certificats digitals per autenticar els clients i el servidor.

---

Fet per a l'exercici del mòdul NF3 - Criptografia i Java.
```
