# Geospatial 

## Coordinates in AraFinder

Coordinates are stored in latitude and longitude using decimal degrees (DD) format. 

This uses the [WGS84](https://epsg.io/4326)  coordinate system.

Note: Sometimes latitude is referred to as y and longitude as x.

## DOC coordinates

Some of the data provided by doc uses x and y to represent points. This uses the New Zealand Transverse Mercator 2000 (NZTM2000) projection. You can read more about it [here](https://epsg.io/2193).

### converting to lat and long

To convert back to latitude and longitude we can use Proj4J library.

Example:
```java
    CRSFactory crsFactory = new CRSFactory();
    CoordinateReferenceSystem sourceCRS = crsFactory.createFromName("EPSG:2193"); // NZTM2000
    CoordinateReferenceSystem targetCRS = crsFactory.createFromName("EPSG:4326"); // WGS84

    CoordinateTransformFactory ctFactory = new CoordinateTransformFactory();
    CoordinateTransform transform = ctFactory.createTransform(sourceCRS, targetCRS);

    ProjCoordinate xy = new ProjCoordinate(x, y); // from
    ProjCoordinate latlon = new ProjCoordinate(); // to

    transform.transform(xy, latlon);

    // latitude = latlong.y;
    // longitude = latlong.x;
```