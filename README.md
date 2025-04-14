[![Maintainability Rating](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=sqale_rating&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Quality Gate Status](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=alert_status&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Reliability Rating](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=reliability_rating&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Security Rating](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=security_rating&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)

[![Bugs](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=bugs&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Code Smells](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=code_smells&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Coverage](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=coverage&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Duplicated Lines (%)](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=duplicated_lines_density&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Lines of Code](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=ncloc&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Security Hotspots](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=security_hotspots&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Technical Debt](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=sqale_index&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)
[![Vulnerabilities](https://sonarqube.hisaas.hcuge.ch/api/project_badges/measure?project=org.weasis.manager%3Aweasis-manager&metric=vulnerabilities&token=sqb_2e225dcd05daa6adc1dc70457a0909057dda3d21)](https://sonarqube.hisaas.hcuge.ch/dashboard?id=org.weasis.manager%3Aweasis-manager)

# Viewer-Hub
Viewer-Hub allows to manage various viewers on a IT Infrastructure. 

## Architecture
![architecture.svg](src/main/resources/documentation/architecture.svg)

## Documentation
http://wiki.hcuge.ch/display/APPPAT/ViewerHub

## Main functionalities
- Launch of Weasis viewers (several launch endpoints, including IHE IID Profile-compatible launch)
- Creation and association of user or machine groups
- Creation of an xml file (manifest) containing the studies, series and instances to be downloaded. This file will then be transmitted to Weasis to load the images into the viewer.
- Manifest storage in a redis cache
- Storage of resources required by the different versions of Weasis on Minio/S3
- Creation of versions of Weasis launched only for certain groups
- Live changed of Weasis properties 
- Versions management of i18n translations used by Weasis
- Compatibility management between versions of Weasis installed on clients and versions of resources uploaded in Viewer-Hub (storage on Minio S3 + cache)
- Pacs connectors management
- Retrieve OAuth2 tokens on IDP to enable Weasis to authenticate on dcm4chee pacs
- Cryptography of launch urls
- Retrieve in Nexus the stored package versions of Weasis

## Launch in local

### Technical stack
- Clone this project: http://git.hcuge.ch:7990/projects/DSSC/repos/stack_technique/browse
- Launch the command "docker-compose up -d": this command will launch config-server and eureka containers

### Docker
- Via the terminal, go to the folder "docker": cd docker
- Then launch the command "docker-compose up -d": this command will launch postgres database, redis cache and minio/s3 containers

### Minio

- Minio console accessible at this address: http://localhost:9090/ with id "viewer-hub" and password "viewer-hub".

![minio_login.png](src/main/resources/documentation/minio_login.png)

- Once logged, go to Administrator -> Buckets and fill the bucket name with "viewer-hub-bucket", then create the bucket.

![minio_bucket_creation.png](src/main/resources/documentation/minio_bucket_creation.png)

![minio_bucket.png](src/main/resources/documentation/minio_bucket.png)

- Then go to User -> Access Keys and create the access key "access-key" with the secret key "secret-key"

![minio_access_key.png](src/main/resources/documentation/minio_access_key.png)

### Nexus

- Nexus console accessible at this address: http://localhost:8086/

### Run configuration 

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
  -DCONFIGSERVER_URI=http://configdecrypt:987654321@localhost:38888
  -DS3_ACCESS_KEY=access-key
  -DS3_SECRET_KEY=secret-key
  -DS3_ENDPOINT=http://localhost:9080
  -DS3_BUCKET_NAME=viewer-hub-bucket
  -DBACKEND_URI=http://localhost:8081
```
- Then clean/install + run...