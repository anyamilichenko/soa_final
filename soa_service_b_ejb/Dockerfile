FROM quay.io/wildfly/wildfly:34.0.1.Final-jdk21

ENV EJB_POOL_MAX_SIZE=30 \
    SERVICE_A_URL=http://haproxy:8080

USER root

# Копируем EJB JAR в deployments
COPY build/libs/soa_service_b_ejb.jar /opt/jboss/wildfly/standalone/deployments/

# Копируем entrypoint скрипт
COPY docker/entrypoint.sh /opt/jboss/entrypoint.sh
RUN chmod +x /opt/jboss/entrypoint.sh && chown jboss:root /opt/jboss/entrypoint.sh

# Экспортируем порты
EXPOSE 8080 9990

USER jboss

ENTRYPOINT ["/opt/jboss/entrypoint.sh"]