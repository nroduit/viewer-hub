

# ViewerHub

[![Sonar](https://sonarcloud.io/api/project_badges/measure?project=nroduit_viewer-hub&metric=ncloc)](https://sonarcloud.io/component_measures?id=nroduit_viewer-hub) [![Sonar](https://sonarcloud.io/api/project_badges/measure?project=nroduit_viewer-hub&metric=coverage)](https://sonarcloud.io/component_measures?id=nroduit_viewer-hub&metric=coverage) [![Sonar](https://sonarcloud.io/api/project_badges/measure?project=nroduit_viewer-hub&metric=reliability_rating)](https://sonarcloud.io/component_measures?id=nroduit_viewer-hub) [![Sonar](https://sonarcloud.io/api/project_badges/measure?project=nroduit_viewer-hub&metric=sqale_rating)](https://sonarcloud.io/component_measures?id=nroduit_viewer-hub) [![Sonar](https://sonarcloud.io/api/project_badges/measure?project=nroduit_viewer-hub&metric=security_rating)](https://sonarcloud.io/component_measures?id=nroduit_viewer-hub) [![Sonar](https://sonarcloud.io/api/project_badges/measure?project=nroduit_viewer-hub&metric=alert_status)](https://sonarcloud.io/dashboard?id=nroduit_viewer-hub)

ViewerHub allows to manage various viewers on a IT Infrastructure.

## Architecture

![architecture.svg](src/main/resources/documentation/architecture.svg)

```mermaid
flowchart TB
    clients[Clients]

    subgraph hub [Viewer-Hub]
        determine[Determine the viewer to display]
    end

    subgraph viewers [Viewers]
        weasis[Weasis]
        ohif[OHIF]
        slicer[3D Slicer]
        retrieve[Retrieve data from the PACS]
    end

    clients --> determine
    determine --> weasis & ohif & slicer
    weasis & ohif & slicer <--> retrieve
    retrieve <--> gateway[Gateway]
    gateway <--> dcm4chee[PACS dcm4chee] & orthanc[PACS Orthanc]
    gateway <--> authType{Authentication type}
    authType <-- Basic --> basic[Basic authentication]
    authType <-- OAuth2 --> oauthType{OAuth2 type}
    oauthType <-- Client credentials --> clientToken[Retrieve a client credentials token]
    oauthType <-- Authorization code --> codeToken[Retrieve an authorization code token]
    clientToken & codeToken <--> keycloak[Keycloak]

    classDef external fill:#fff3e0,stroke:#e65100
    classDef step fill:#e3f2fd,stroke:#1565c0
    classDef viewer fill:#e8f5e9,stroke:#2e7d32
    classDef choice fill:#f3e5f5,stroke:#6a1b9a,stroke-dasharray:4
    classDef token fill:#ffebee,stroke:#c62828
    class clients,gateway,dcm4chee,orthanc,keycloak external
    class determine,retrieve step
    class weasis,ohif,slicer viewer
    class authType,oauthType choice
    class basic,clientToken,codeToken token
    style hub fill:#f5f8fd,stroke:#c5d5ee
    style viewers fill:#f5f8fd,stroke:#c5d5ee
```

Note: Currently in our example Weasis is still using the authentication filled in the manifest to retrieve data from the pacs.

## Documentation

https://weasis.org/en/viewer-hub/index.html

## Main functionalities
- Launch of multiple viewers (Weasis, OHIF, 3D Slicer) with several launch endpoints, including IHE IID Profile-compatible launch
- Viewer selection rules based on a combination of list of modalities and archive
- Creation and association of user or machine groups
- Creation of an xml file (manifest) containing the studies, series and instances to be downloaded. This file will then be transmitted to Weasis to load the images into the viewer.
- Manifest storage in a redis cache
- Storage of resources required by the different versions of Weasis on RustFS/S3
- Creation of versions of Weasis launched only for certain groups
- Live changes of Weasis properties
- Versions management of i18n translations used by Weasis
- Compatibility management between versions of Weasis installed on clients and versions of resources uploaded in Viewer-Hub (storage on RustFS S3 + cache)
- Pacs connectors management
- Retrieve OAuth2 tokens on IDP to enable Weasis to authenticate on dcm4chee pacs
- Cryptography of launch urls
- Retrieve in Nexus the stored package versions of Weasis

## Launch the different containers in local

The script `docker/scripts/stack.sh` manages all the containers except ViewerHub, which runs from the IDE:

```bash
cd docker
./scripts/stack.sh start    # start and wait until every service is healthy, then show the URLs and logins
./scripts/stack.sh stop     # stop; the data is kept
./scripts/stack.sh reset    # remove the containers and all the data (volumes and dcm4chee folder)
./scripts/stack.sh status   # state of the containers
./scripts/stack.sh logs     # follow the logs (add a service name for one service)
./scripts/stack.sh info     # URLs and logins
```

`./scripts/start.sh` and `./scripts/stop.sh` remain as shortcuts.

The settings and logins come from `docker/.env`, which the first start creates from `docker/.env.example`.
One login opens every web console: ViewerHub, Keycloak, RustFS, WildFly and Nexus (`admin` / `viewerhub` by default).
After changing `docker/.env`, run `./scripts/stack.sh reset` and `start` so that every component is initialized with the new values.

## RustFS

The service "create-bucket" in docker-compose.local.yml will launch the creation of a bucket and an access key for ViewerHub.

It is also possible to create the bucket/access key manually:

- Access to the RustFS console at <http://localhost:9090> with the login of `docker/.env`.

- Once logged in, create the bucket "viewer-hub-bucket".
- Then create the access key "access-key" with the secret key "secret-key" and the policy of `docker/readwrite-policy.json`.

## Keycloak

Access the Keycloak console at <http://localhost:8085> with the login of `docker/.env`.

When launching Keycloak with the docker-compose file keycloak.yml in the docker folder, a configuration is directly imported in the keycloak container.
This configuration will create:

- a realm "viewer-hub"
- a client "viewer-hub" in order for the manager to connect with the authorization grant type "authorization_code"
- a user with the login of `docker/.env` and the role "admin", in order to access the "secured" views of the application

## Dcm4chee

In order to access to the pacs dcm4chee:

```
http://localhost:8080/dcm4chee-arc/ui2/en/study/study
```

`./scripts/stack.sh start` stores the files of `docker/dicom-examples` in dcm4chee.
To add other studies, use "More functions" -> "Upload DICOM Object" -> "Select the STOW-RS server": "DCM4CHEE".

## Nexus

- Nexus console accessible at this address: http://localhost:8086/

## Orthanc

In order to access to the pacs orthanc:
```
http://localhost:8042
```

Orthanc has no login in the local stack (`AuthenticationEnabled` is false in `docker/orthanc/orthanc.json`).

`./scripts/stack.sh start` stores the files of `docker/dicom-examples` in Orthanc.
To add other studies, use "Upload" -> "Select files to upload" and then "Start the upload".

## Run configuration

- Configure the run configuration and add in VM options the following properties:
```
  -Duser.timezone=UTC
  -DENVIRONMENT=local
  -DEUREKA_CLIENT_SERVICE_URL_DEFAULT_ZONE=http://localhost:8761/eureka
  -DREGION=local
  -DDATACENTER=local
  -Dserver.port=8081
  -Dmanagement.server.port=19001
  -DBACKEND_URI=http://localhost:8081
  -DDB_HOST=localhost
  -DDB_PORT=45101
  -DDB_NAME=viewer-hub
  -DDB_USER=viewer-hub
  -DDB_PASSWORD=viewer-hub
  -DCONFIGSERVER_URI=http://localhost:8888
  -DS3_ACCESS_KEY=access-key
  -DS3_SECRET_KEY=secret-key
  -DS3_ENDPOINT=http://localhost:9080
  -DS3_BUCKET_NAME=viewer-hub-bucket
  -DBACKEND_URI=http://localhost:8081
```
- Then clean/install + run...

## Viewer Hub

In order to access to viewer-hub:
```
http://localhost:8081
```
with the login of `docker/.env` (`admin` / `viewerhub` by default).

## Eureka

Once ViewerHub launched, it is possible to see the registration of the service at this address:
```
http://localhost:8761
```

## Viewer-Hub Gateway

ViewerHub gateway is used to handle different type of authentication in order for viewers to get authentified when requesting data from the pacs.

ViewerHub Gateway handles basic authentication and oAuth2 (client credential and authorization code flow).

In order to run Viewer-hub gateway for the viewers OHIF and 3D Slicer: https://github.com/nroduit/viewer-hub-gateway

## Launch the viewers

`./scripts/stack.sh start` stores the samples of `docker/dicom-examples` in dcm4chee and Orthanc.
They come from the BIR test data, the NEMA WG04 compression samples and the Enhanced CT and MR samples of David Clunie, and cover several modalities, multiframe images and transfer syntaxes.
Each link opens a sample in a viewer from one archive:

| Folder | Patient ID | Content | Weasis | OHIF | 3D Slicer |
|---|---|---|---|---|---|
| `ct-enhanced` | `0050` | Enhanced CT of 52 frames, JPEG-LS, 9.7 MB | [dcm4chee][ct-weasis-dcm4chee] · [Orthanc][ct-weasis-orthanc] | [dcm4chee][ct-ohif-dcm4chee] · [Orthanc][ct-ohif-orthanc] | [dcm4chee][ct-slicer-dcm4chee] · [Orthanc][ct-slicer-orthanc] |
| `mr-enhanced` | `MF-compression-frag` | Enhanced MR of 19 frames, JPEG 2000, 820 KB | [dcm4chee][mr-weasis-dcm4chee] · [Orthanc][mr-weasis-orthanc] | [dcm4chee][mr-ohif-dcm4chee] · [Orthanc][mr-ohif-orthanc] | [dcm4chee][mr-slicer-dcm4chee] · [Orthanc][mr-slicer-orthanc] |
| `cr` | `9RG1` | CR of the thorax, JPEG-LS, 4 MB | [dcm4chee][cr-weasis-dcm4chee] · [Orthanc][cr-weasis-orthanc] | [dcm4chee][cr-ohif-dcm4chee] · [Orthanc][cr-ohif-orthanc] | [dcm4chee][cr-slicer-dcm4chee] · [Orthanc][cr-slicer-orthanc] |
| `xa-cine` | `PIDBIRXA1` | XA cine of 26 frames, JPEG-LS, 4.6 MB | [dcm4chee][xa-weasis-dcm4chee] · [Orthanc][xa-weasis-orthanc] | [dcm4chee][xa-ohif-dcm4chee] · [Orthanc][xa-ohif-orthanc] | [dcm4chee][xa-slicer-dcm4chee] · [Orthanc][xa-slicer-orthanc] |
| `us-multiframe` | `IDBIRUS2` | US of 32 frames, JPEG-LS, 12 KB | [dcm4chee][us-weasis-dcm4chee] · [Orthanc][us-weasis-orthanc] | [dcm4chee][us-ohif-dcm4chee] · [Orthanc][us-ohif-orthanc] | [dcm4chee][us-slicer-dcm4chee] · [Orthanc][us-slicer-orthanc] |
| `us-multiframe` | `DAC006_USPL` | US palette color of 11 frames, JPEG-LS, 260 KB | [dcm4chee][us-palette-weasis-dcm4chee] · [Orthanc][us-palette-weasis-orthanc] | [dcm4chee][us-palette-ohif-dcm4chee] · [Orthanc][us-palette-ohif-orthanc] | [dcm4chee][us-palette-slicer-dcm4chee] · [Orthanc][us-palette-slicer-orthanc] |
| `nm-multiframe` | `PIDBIRNM1` | NM, four studies opened by patient ID: renogram (71 frames), gated (16), rest (29) and whole body, JPEG-LS, 332 KB | [dcm4chee][nm-weasis-dcm4chee] · [Orthanc][nm-weasis-orthanc] | [dcm4chee][nm-ohif-dcm4chee] · [Orthanc][nm-ohif-orthanc] | [dcm4chee][nm-slicer-dcm4chee] · [Orthanc][nm-slicer-orthanc] |
| `sc-multiframe` | `PIDBIRMF4` | Secondary capture true color of 64 frames, JPEG-LS, 832 KB | [dcm4chee][sc-weasis-dcm4chee] · [Orthanc][sc-weasis-orthanc] | [dcm4chee][sc-ohif-dcm4chee] · [Orthanc][sc-ohif-orthanc] | [dcm4chee][sc-slicer-dcm4chee] · [Orthanc][sc-slicer-orthanc] |
| `mg` | `009005` | Mammography with a linear VOI function, JPEG-LS, 1.8 MB | [dcm4chee][mg-weasis-dcm4chee] · [Orthanc][mg-weasis-orthanc] | [dcm4chee][mg-ohif-dcm4chee] · [Orthanc][mg-ohif-orthanc] | [dcm4chee][mg-slicer-dcm4chee] · [Orthanc][mg-slicer-orthanc] |
| `sr` | `PIKR752962` | Basic text SR and the MR image it references, uncompressed, 136 KB | [dcm4chee][sr-weasis-dcm4chee] · [Orthanc][sr-weasis-orthanc] | [dcm4chee][sr-ohif-dcm4chee] · [Orthanc][sr-ohif-orthanc] | [dcm4chee][sr-slicer-dcm4chee] · [Orthanc][sr-slicer-orthanc] |
| `pdf` | `DAC009_REPPDF` | Encapsulated PDF report, 268 KB | [dcm4chee][pdf-weasis-dcm4chee] · [Orthanc][pdf-weasis-orthanc] | [dcm4chee][pdf-ohif-dcm4chee] · [Orthanc][pdf-ohif-orthanc] | [dcm4chee][pdf-slicer-dcm4chee] · [Orthanc][pdf-slicer-orthanc] |

[ct-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.50.1166562673.14401&archive=dcm4chee-local
[ct-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.50.1166562673.14401&archive=orthanc-local
[ct-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.50.1166562673.14401&archive=dcm4chee-local
[ct-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.50.1166562673.14401&archive=orthanc-local
[ct-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.50.1166562673.14401&archive=dcm4chee-local
[ct-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.50.1166562673.14401&archive=orthanc-local
[mr-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.5000.1166546115.14677&archive=dcm4chee-local
[mr-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.5000.1166546115.14677&archive=orthanc-local
[mr-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.5000.1166546115.14677&archive=dcm4chee-local
[mr-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.5000.1166546115.14677&archive=orthanc-local
[mr-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.5000.1166546115.14677&archive=dcm4chee-local
[mr-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.5000.1166546115.14677&archive=orthanc-local
[cr-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.9.20040826185059.5457&archive=dcm4chee-local
[cr-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.9.20040826185059.5457&archive=orthanc-local
[cr-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.9.20040826185059.5457&archive=dcm4chee-local
[cr-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.9.20040826185059.5457&archive=orthanc-local
[cr-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.9.20040826185059.5457&archive=dcm4chee-local
[cr-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.9.20040826185059.5457&archive=orthanc-local
[xa-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.2.392.200036.9116.3.1.19720222.4.0.1691307932901277&archive=dcm4chee-local
[xa-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.2.392.200036.9116.3.1.19720222.4.0.1691307932901277&archive=orthanc-local
[xa-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=1.2.392.200036.9116.3.1.19720222.4.0.1691307932901277&archive=dcm4chee-local
[xa-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=1.2.392.200036.9116.3.1.19720222.4.0.1691307932901277&archive=orthanc-local
[xa-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.2.392.200036.9116.3.1.19720222.4.0.1691307932901277&archive=dcm4chee-local
[xa-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.2.392.200036.9116.3.1.19720222.4.0.1691307932901277&archive=orthanc-local
[us-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.21367.0.1.13.1008&archive=dcm4chee-local
[us-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.21367.0.1.13.1008&archive=orthanc-local
[us-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.21367.0.1.13.1008&archive=dcm4chee-local
[us-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.21367.0.1.13.1008&archive=orthanc-local
[us-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.21367.0.1.13.1008&archive=dcm4chee-local
[us-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.21367.0.1.13.1008&archive=orthanc-local
[us-palette-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.99.1.2008629345.2009981611.1359218327649.51.0&archive=dcm4chee-local
[us-palette-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.99.1.2008629345.2009981611.1359218327649.51.0&archive=orthanc-local
[us-palette-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.99.1.2008629345.2009981611.1359218327649.51.0&archive=dcm4chee-local
[us-palette-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.99.1.2008629345.2009981611.1359218327649.51.0&archive=orthanc-local
[us-palette-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.99.1.2008629345.2009981611.1359218327649.51.0&archive=dcm4chee-local
[us-palette-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.99.1.2008629345.2009981611.1359218327649.51.0&archive=orthanc-local
[nm-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&patientID=PIDBIRNM1&archive=dcm4chee-local
[nm-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&patientID=PIDBIRNM1&archive=orthanc-local
[nm-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&patientID=PIDBIRNM1&archive=dcm4chee-local
[nm-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&patientID=PIDBIRNM1&archive=orthanc-local
[nm-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&patientID=PIDBIRNM1&archive=dcm4chee-local
[nm-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&patientID=PIDBIRNM1&archive=orthanc-local
[sc-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.21367.0.1.13.1005&archive=dcm4chee-local
[sc-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.21367.0.1.13.1005&archive=orthanc-local
[sc-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.21367.0.1.13.1005&archive=dcm4chee-local
[sc-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.21367.0.1.13.1005&archive=orthanc-local
[sc-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.21367.0.1.13.1005&archive=dcm4chee-local
[sc-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.21367.0.1.13.1005&archive=orthanc-local
[mg-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.9005.1139672938.9673.0&archive=dcm4chee-local
[mg-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.9005.1139672938.9673.0&archive=orthanc-local
[mg-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.9005.1139672938.9673.0&archive=dcm4chee-local
[mg-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.9005.1139672938.9673.0&archive=orthanc-local
[mg-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.9005.1139672938.9673.0&archive=dcm4chee-local
[mg-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.9005.1139672938.9673.0&archive=orthanc-local
[sr-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=2.16.840.1.113662.4.8796818069641.798806497.93296077602350.10&archive=dcm4chee-local
[sr-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=2.16.840.1.113662.4.8796818069641.798806497.93296077602350.10&archive=orthanc-local
[sr-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=2.16.840.1.113662.4.8796818069641.798806497.93296077602350.10&archive=dcm4chee-local
[sr-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=2.16.840.1.113662.4.8796818069641.798806497.93296077602350.10&archive=orthanc-local
[sr-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=2.16.840.1.113662.4.8796818069641.798806497.93296077602350.10&archive=dcm4chee-local
[sr-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=2.16.840.1.113662.4.8796818069641.798806497.93296077602350.10&archive=orthanc-local
[pdf-weasis-dcm4chee]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.0.1359229044.2601.0&archive=dcm4chee-local
[pdf-weasis-orthanc]: http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.6.1.4.1.5962.1.2.0.1359229044.2601.0&archive=orthanc-local
[pdf-ohif-dcm4chee]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.0.1359229044.2601.0&archive=dcm4chee-local
[pdf-ohif-orthanc]: http://localhost:8081/display?viewer=OHIF&studyUID=1.3.6.1.4.1.5962.1.2.0.1359229044.2601.0&archive=orthanc-local
[pdf-slicer-dcm4chee]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.0.1359229044.2601.0&archive=dcm4chee-local
[pdf-slicer-orthanc]: http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.6.1.4.1.5962.1.2.0.1359229044.2601.0&archive=orthanc-local

The Weasis and OHIF links use `/display`, for the Spring profile "connectors-dicom-no-gtw".
With "connectors-dicom-gtw" or "connectors-dicomweb-gtw", replace `/display` with `/display/auth`.
3D Slicer needs the gateway, so its links use `/display/auth`; install 3D Slicer on your machine to use them.
To open another study, replace `studyUID` in a link, or use `patientID` to open all the studies of a patient.
After `reset`, run `start` again before opening a link: a URL opened while an archive is empty gets an empty manifest, which stays in the cache for 3 minutes.

### Signed configuration of Weasis 5

A Weasis 5 release accepts the configuration served by ViewerHub only when it is signed by a key it knows; a preview installation also accepts an unsigned one.
ViewerHub serves the configuration of a Weasis 5 client at `/overrideConfig/{packageVersionId}/{launchConfigId}/{groupId}/base.json` and its signature beside it, at `base.json.sig`.

1. Generate a site key pair with the IntegrityTool of `weasis-launcher.jar`:

   ```bash
   java -cp weasis-launcher.jar org.weasis.launcher.integrity.IntegrityTool keygen ./keys site-example
   ```

2. Give the private key `site-example.key` to ViewerHub from a secret file, `weasis.integrity.key-file=/run/secrets/site-example.key`, or from the environment, `WEASIS_INTEGRITY_KEY` with `WEASIS_INTEGRITY_KEY_ID=site-example`.
   Never commit it.
3. Install the public key `site-example.pub` in `<application folder>/launcher/integrity-keys/` of every Weasis installation, the folder of the installed `weasis-launcher.jar` (a launcher set served by ViewerHub reads the keys there too).
   The file name is the id of the key.

ViewerHub signs only the configuration of a package whose own `base.json` is signed by a key it trusts: the Weasis release keys, and the `<id>.pub` files of `weasis.integrity.package-keys-dir` for a site that builds its own packages (sign them with `IntegrityTool sign`, or build with `-Dweasis.release.key=<id>.key`).
When it serves a configuration, it reads `conf/base.json` and `conf/base.json.sig` of the package from S3 (once per build) and verifies them; the database is never trusted for what is signed.
A group is signed only when, compared with the signed package, it adds no property, gives none twice, and changes none of those that decide the code, the JVM or the trust of the client: `weasis.plugins.*`, `weasis.plugin.*`, `weasis.launcher.*` (JVM options included), `weasis.commands.*`, `weasis.integrity*`, `weasis.config.*`, `weasis.bootstrap.*`, `weasis.codebase*`, `weasis.i18n*`, `weasis.resources.*`, `weasis.requires.*`, the native library and look-and-feel keys, and the JVM and network keys (`java.`, `javax.`, `jdk.`, `sun.`, `http.`, …), since every property becomes a system property of the client.

Translations: a Weasis 5 package that carries its translation packages (`bin-dist/weasis/bundle-i18n`) gets `weasis.i18n` pointing to them in its codebase, not to the i18n distribution uploaded apart. Those are the packages its signed integrity list names, and a release client loads no other one (it stays in English). Packages without `bundle-i18n`, and 4.x packages, keep the uploaded distribution.
The other preferences (name, theme, locale, DICOM nodes, …) can be changed per group and stay signed.
A package without a valid signature, or a group outside these rules, is still served with its digests but without a signature, so a release installation of Weasis refuses it and runs its installed package; to change the plugins of a group for release clients, build and sign a package of your own with a package key.
This way, writing in the bucket or in the database is not enough to have the hub sign what a client loads.

Against the replay of a captured or older configuration:

- what the hub signs carries an expiry in its integrity object (`expires`), between one and two times `weasis.integrity.validity` ahead (24 hours by default); a Weasis 5 client refuses a signature past it;
- the hub does not sign a package older than the floor of the Weasis release keys (the oldest version without a known security issue) or `weasis.integrity.floor`, the higher, so that a package version pointed to an older build is served unsigned; the Weasis clients apply the floor of their installed launcher too.

ViewerHub logs the id of the key at start, and does not start when a configured key or package keys folder cannot be read.
To check a client, run `weasis:info --integrity` in Weasis: the level is `signed` with the id of the site key.

## Package versions refresh and circuit breaker

The available Weasis package versions (S3 + DB) are computed into the cache by `PackageServiceImpl.refreshAvailablePackageVersion()`, executed through `PackageVersionRefresher`.
If this computation fails (S3, DB, network...), it is automatically retried until it succeeds, protected by
the Resilience4j `@CircuitBreaker` annotation (circuit breaker `packageVersionRefresh`, with a fallback method).

Triggers of the refresh:
- Every 8h (and at startup)
- Retry job (`PackageVersionRefreshRetryJob`) every minute, only when the last refresh failed and the circuit is not open
- Upload / deletion of a package version

```
 Refresh triggers (8h, retry job, upload/delete)
                     |
                     v
       refreshAvailablePackageVersion()
                     |
                     v
          +----------------------+
          |   Circuit breaker    |
          +----------------------+
           |CLOSED     |OPEN          |HALF-OPEN
           |           |(5 min)       |(1 trial call)
           v           v              v
       run refresh   call rejected   run refresh
                     -> fallback
           |
     +-----+------+
  success       failure (S3/DB/network)
     |              |
     |              v
     |        fallback: log warn, pending = true
     v              (cache untouched until the computation completes)
  pending = false
```

Example of an outage and its recovery:

```
t=0      Refresh                  -> failure 1/3  circuit CLOSED      pending=true
t=1min   Retry job                -> failure 2/3  circuit CLOSED      pending=true
t=2min   Retry job                -> failure 3/3  circuit OPEN        pending=true
t=3..6min Retry job               no retry while the circuit is OPEN
t=7min   5 min elapsed            circuit HALF-OPEN (automatic)
t<=8min  Retry job (trial call)   -> failure      circuit OPEN (5 min)
...      one trial every ~6 min while the outage lasts
t=N      Outage solved
t<=N+6min Retry job (trial call)  -> success      circuit CLOSED      pending=false
```

Notes:
- The retry job runs every minute: it retries when the circuit is closed or half-open (1 min), and does nothing while it is open (5 min).
  The open state also protects against the other callers (upload, deletion).
- There is no timeout on the refresh: a call blocked forever is neither a success nor a failure (rely on the S3/DB client timeouts).
- If a failure happens after the cache has been cleared, the cache may stay partial until the next retry.
- The annotation only applies to calls going through the Spring proxy: `PackageServiceImpl` therefore delegates the refresh (as a `Runnable`) to the `PackageVersionRefresher` bean, which holds the `@CircuitBreaker` and the pending state.

Circuit breaker properties (`application.yml`, `resilience4j.circuitbreaker.instances.packageVersionRefresh`):

| Property | Default | Description |
|----------|---------|-------------|
| `sliding-window-size` / `minimum-number-of-calls` | `3` | Calls evaluated before opening the circuit |
| `failure-rate-threshold` | `100` | Percentage of failures opening the circuit |
| `wait-duration-in-open-state` | `5m` | Time in open state before the trial call |
| `permitted-number-of-calls-in-half-open-state` | `1` | Trial calls in half-open state |

Retry job: `viewer-hub.package-version-refresh.retry-delay-ms` (default `60000`), delay between two executions (retry when the circuit is closed or half-open).

