# This Dockerfile uses multi-stage builds. The prep stage is used
# to prepare any needed files for use in the final image. This avoids
# having to do cleanup inside of steps in the final image.
#
# The image is built for linux/amd64 and linux/arm64. The prep stage runs on
# the build host's platform since its output is platform independent, and the
# final stage has no RUN instructions, so no CPU emulation (QEMU) is needed to
# build the non-native platform. Keep it that way: a RUN in the final stage
# fails on hosts without binfmt/QEMU configured.

# Prep Stage
FROM --platform=$BUILDPLATFORM alpine as prep

RUN apk add --no-cache unzip
RUN mkdir /prep jars
COPY maven/solr-schema-${project.version}.jar /jars
RUN unzip /jars/solr-schema-${project.version}.jar -d /prep

# Final Image Stage
FROM solr:${solr.version}
ENV CONFIG_SRC=/seed \
    CORE_DEST=/var/solr/data
# Copy solr libs
COPY maven/jts-core-${jts.spatial4j.version}.jar /opt/solr/server/solr-webapp/webapp/WEB-INF/lib/

# Copy all solr core configurations to /seed directory
COPY --chown=solr:solr --from=prep /prep/solr/conf/ /seed/
COPY --chmod=755 maven/createCore.sh /usr/local/bin/create-ddf-core

# Add ddf-solr entrypoint
COPY --chmod=755 maven/docker-ddf-solr-entrypoint.sh /usr/local/bin/docker-ddf-solr-entrypoint

USER solr
ENTRYPOINT ["/usr/local/bin/docker-ddf-solr-entrypoint"]
CMD ["solr-foreground"]
