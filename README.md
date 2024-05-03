
# Weasis-Manager
Weasis-Manager allow to manage Weasis viewers on a IT Infrastructure. 

## Architecture

<img alt="architecture.png" src="src/main/resources/documentation/architecture.png" width="600"/>

## Documentation
http://wiki.hcuge.ch/display/APPPAT/Weasis+Manager

## Main functionalities
- Launch of Weasis viewers (several launch endpoints, including IHE IID Profile-compatible launch)
- Creation and association of user or machine groups
- Creation of an xml file (manifest) containing the studies, series and instances to be downloaded. This file will then be transmitted to Weasis to load the images into the viewer.
- Manifest storage in a redis cache
- Storage of resources required by the different versions of Weasis on Minio/S3
- Creation of versions of Weasis launched only for certain groups
- Live changed of Weasis properties 
- Versions management of i18n translations used by Weasis
- Compatibility management between versions of Weasis installed on clients and versions of resources uploaded in Weasis-Manager (storage on Minio S3 + cache)
- Pacs connectors management
- récupération d'un token oauth2 pour permettre à Weasis de s'authentifier sur les pacs dcm4chee
- Retrieve OAuth2 tokens on IDP to enable Weasis to authenticate on dcm4chee pacs
- Cryptography of launch urls

## Launch in local

### Technical stack
- Clone this project: http://git.hcuge.ch:7990/projects/DSSC/repos/stack_technique/browse
- Launch the command "docker-compose up -d": this command will launch config-server and eureka containers

### Docker
- Via the terminal, go to the folder "docker": cd docker
- Then launch the command "docker-compose up -d": this command will launch postgres database, redis cache and minio/s3 containers

### Minio

- Minio console accessible at this address: http://localhost:9090/ with id "weasis-manager" and password "weasis-manager".

<img alt="minio_login.png" src="src/main/resources/documentation/minio_login.png" width="600"/>

- Once logged, go to Administrator -> Buckets and fill the bucket name with "weasis-manager-bucket", then create the bucket.

<img alt="minio_bucket_creation.png" src="src/main/resources/documentation/minio_bucket_creation.png" width="600"/>

<img alt="minio_bucket.png" src="src/main/resources/documentation/minio_bucket.png" width="600"/>

- Then go to User -> Access Keys and create the access key "access-key" with the secret key "secret-key"

<img alt="minio_access_key.png" src="src/main/resources/documentation/minio_access_key.png" width="600"/>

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
  -DDB_NAME=weasis-manager
  -DDB_USER=weasis-manager
  -DDB_PASSWORD=weasis-manager
  -DCONFIGSERVER_URI=http://configdecrypt:987654321@localhost:38888
  -DS3_ACCESS_KEY=access-key
  -DS3_SECRET_KEY=secret-key
  -DS3_ENDPOINT=http://localhost:9080
  -DS3_BUCKET_NAME=weasis-manager-bucket
  -DBACKEND_URI=http://localhost:8081
```
- Then clean/install + run...