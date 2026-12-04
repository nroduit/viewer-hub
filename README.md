

# ViewerHub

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

## Local Testing

If there is an issue with the cors when testing and launching below urls in local, open Chrome without cors: in cmd => "C:\Program Files\Google\Chrome\Application\chrome.exe" --user-data-dir="C:\chrome-dev-data" --disable-web-security

## Launch Weasis

The launch URLs below open the example study of `docker/dicom-examples`, which `./scripts/stack.sh start` stores in dcm4chee and Orthanc.
After `reset`, run `start` again before opening them: a URL opened while an archive is empty gets an empty manifest, which stays in the cache for 3 minutes.

Spring profile "connectors-dicom-no-gtw":

Dcm4chee:
```
http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=dcm4chee-local
```

Orthanc:
```
http://localhost:8081/display?viewer=WEASIS&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=orthanc-local
```

Spring profile "connectors-dicom-gtw":

Dcm4chee:
```
http://localhost:8081/display/auth?viewer=WEASIS&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=dcm4chee-local
```

Orthanc:
```
http://localhost:8081/display/auth?viewer=WEASIS&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=orthanc-local
```

### Signed configuration of Weasis 5

A Weasis 5 release accepts the configuration served by ViewerHub only when it is signed by a key it knows; a preview installation also accepts an unsigned one.
ViewerHub serves the configuration of a Weasis 5 client at `/overrideConfig/{packageVersionId}/{launchConfigId}/{groupId}/base.json` and its signature beside it, at `base.json.sig`.

1. Generate a site key pair with the IntegrityTool of `weasis-launcher.jar`:

   ```bash
   java -cp weasis-launcher.jar org.weasis.launcher.integrity.IntegrityTool keygen ./keys site-example
   ```

2. Give the private key `site-example.key` to ViewerHub from a secret file, `weasis.integrity.key-file=/run/secrets/site-example.key`, or from the environment, `WEASIS_INTEGRITY_KEY` with `WEASIS_INTEGRITY_KEY_ID=site-example`.
   Never commit it.
3. Install the public key `site-example.pub` in the `integrity-keys` folder beside `weasis-launcher.jar` of every Weasis installation.
   The file name is the id of the key.

ViewerHub logs the id of the key at start, and does not start when a configured key cannot be read.
To check a client, run `weasis:info --integrity` in Weasis: the level is `signed` with the id of the site key.

## Launch Ohif

Spring profile "connectors-dicom-no-gtw":

Dcm4chee
```
http://localhost:8081/display?viewer=OHIF&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=dcm4chee-local
```

Orthanc
```
http://localhost:8081/display?viewer=OHIF&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=orthanc-local
```

Spring profile "connectors-dicom-gtw" or "connectors-dicomweb-gtw":

Dcm4chee
```
http://localhost:8081/display/auth?viewer=OHIF&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=dcm4chee-local
```

Orthanc
```
http://localhost:8081/display/auth?viewer=OHIF&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=orthanc-local
```

## Launch 3D Slicer

You need to install 3D Slicer in your machine to use it.

Spring profile "connectors-dicom-gtw" or "connectors-dicomweb-gtw":

Dcm4chee
```
http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=dcm4chee-local
```

Orthanc
```
http://localhost:8081/display/auth?viewer=SLICER&studyUID=1.3.12.2.1107.5.1.4.54023.30000004093013443132800000021&archive=orthanc-local
```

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

