package com.nammarailu.buddy.data.local

import com.nammarailu.buddy.data.model.District
import com.nammarailu.buddy.data.model.Station
import com.nammarailu.buddy.data.model.StationTrainCrossRef
import com.nammarailu.buddy.data.model.Train
import com.nammarailu.buddy.data.model.TrainType

/**
 * Karnataka master data preloaded per the spec (Section 3.2 & 3.3).
 * Intermediate stations on train routes use placeholder codes for now; they can be
 * extended later without breaking the schema.
 */
object SeedData {

    val districts = listOf(
        District("BLR", "Bengaluru", "ಬೆಂಗಳೂರು"),
        District("MYS", "Mysuru", "ಮೈಸೂರು"),
        District("MAQ", "Mangaluru", "ಮಂಗಳೂರು"),
        District("UBL", "Hubballi", "ಹುಬ್ಬಳ್ಳಿ"),
        District("BGM", "Belagavi", "ಬೆಳಗಾವಿ"),
        District("DVG", "Davanagere", "ದಾವಣಗೆರೆ")
    )

    val stations = listOf(
        Station("SBC",  "KSR Bengaluru City Junction", "BLR", 12.9762, 77.5713, 500f, 10),
        Station("YPR",  "Yeshvantpur Junction",        "BLR", 13.0287, 77.5544, 500f, 6),
        Station("MYS",  "Mysuru Junction",             "MYS", 12.3158, 76.6394, 500f, 6),
        Station("MAQ",  "Mangaluru Central",           "MAQ", 12.8651, 74.8427, 500f, 4),
        Station("MAJN", "Mangaluru Junction",          "MAQ", 12.8796, 74.8836, 500f, 4),
        Station("UBL",  "Hubballi Junction",           "UBL", 15.3510, 75.1379, 500f, 8),
        Station("BGM",  "Belagavi Railway Station",    "BGM", 15.8492, 74.5016, 500f, 4),
        Station("DVG",  "Davanagere Railway Station",  "DVG", 14.4661, 75.9218, 500f, 3),

        // Intermediate/route-only stations referenced by trains below
        Station("TK",   "Tumakuru",                    "BLR", 13.3392, 77.1140, 500f, 2),
        Station("HAS",  "Hassan Junction",             "MYS", 13.0075, 76.1062, 500f, 3),
        Station("MYA",  "Mandya",                      "MYS", 12.5240, 76.8958, 500f, 2),
        Station("UD",   "Udupi",                       "MAQ", 13.3409, 74.7421, 500f, 2),
        Station("BNTL", "Bantwal",                     "MAQ", 12.9032, 75.0349, 500f, 2),
        Station("KAWR", "Karwar",                      "MAQ", 14.8009, 74.1296, 500f, 2),
        Station("BAY",  "Ballari",                     "UBL", 15.1394, 76.9214, 500f, 3),
        Station("BGK",  "Bagalkot",                    "BGM", 16.1691, 75.6615, 500f, 2),
        Station("SME",  "Shivamogga",                  "DVG", 13.9299, 75.5681, 500f, 3),
        Station("HRR",  "Harihara",                    "DVG", 14.5121, 75.8116, 500f, 2)
    )

    val trains = listOf(
        // Bengaluru (SBC)
        Train("56264", "Kaveri Passenger",      TrainType.LOCAL_PASSENGER.name, "SBC", "MYS",
            routeStations = listOf("SBC","KGI","RMGM","MYA","MYS"), coachLayout = "STANDARD_LOCAL"),
        Train("16216", "Chamundi Express",      TrainType.EXPRESS.name,         "SBC", "MYS",
            routeStations = listOf("SBC","MYA","MYS"), coachLayout = "STANDARD_EXPRESS"),
        Train("56501", "Tippu Local",           TrainType.LOCAL_PASSENGER.name, "SBC", "TK",
            routeStations = listOf("SBC","YPR","TK"), coachLayout = "STANDARD_LOCAL"),
        Train("56513", "Vrushabhavathi Fast",   TrainType.LOCAL_PASSENGER.name, "SBC", "HAS",
            routeStations = listOf("SBC","TK","HAS"), coachLayout = "STANDARD_LOCAL"),

        // Mysuru (MYS) — Kaveri & Chamundi are the same physical trains (same numbers)
        Train("56511", "Hemavathi Local",       TrainType.LOCAL_PASSENGER.name, "MYS", "HAS",
            routeStations = listOf("MYS","MYA","HAS"), coachLayout = "STANDARD_LOCAL"),
        Train("56512", "Krishnaraja Passenger", TrainType.LOCAL_PASSENGER.name, "MYS", "MYA",
            routeStations = listOf("MYS","MYA"), coachLayout = "STANDARD_LOCAL"),

        // Mangaluru (MAQ)
        Train("56640", "Netravathi Passenger",  TrainType.LOCAL_PASSENGER.name, "MAQ", "UD",
            routeStations = listOf("MAQ","UD"), coachLayout = "STANDARD_LOCAL"),
        Train("56641", "Kudla Local",           TrainType.LOCAL_PASSENGER.name, "MAQ", "BNTL",
            routeStations = listOf("MAQ","BNTL"), coachLayout = "STANDARD_LOCAL"),
        Train("16589", "Sahyadri Express",      TrainType.EXPRESS.name,         "MAQ", "UBL",
            routeStations = listOf("MAQ","UD","UBL"), coachLayout = "STANDARD_EXPRESS"),
        Train("56642", "Konkan Passenger",      TrainType.LOCAL_PASSENGER.name, "MAQ", "KAWR",
            routeStations = listOf("MAQ","UD","KAWR"), coachLayout = "STANDARD_LOCAL"),

        // Hubballi (UBL)
        Train("56902", "Tungabhadra Passenger", TrainType.LOCAL_PASSENGER.name, "UBL", "BAY",
            routeStations = listOf("UBL","BAY"), coachLayout = "STANDARD_LOCAL"),
        Train("56903", "Malaprabha Local",      TrainType.LOCAL_PASSENGER.name, "UBL", "BGM",
            routeStations = listOf("UBL","BGM"), coachLayout = "STANDARD_LOCAL"),
        Train("56904", "Karnataka Passenger",   TrainType.LOCAL_PASSENGER.name, "UBL", "SBC",
            routeStations = listOf("UBL","DVG","SBC"), coachLayout = "STANDARD_LOCAL"),

        // Belagavi (BGM)
        Train("56905", "Rani Chennamma Passenger", TrainType.LOCAL_PASSENGER.name, "BGM", "SBC",
            routeStations = listOf("BGM","UBL","DVG","SBC"), coachLayout = "STANDARD_LOCAL"),
        Train("56906", "Ghataprabha Local",     TrainType.LOCAL_PASSENGER.name, "BGM", "BGK",
            routeStations = listOf("BGM","BGK"), coachLayout = "STANDARD_LOCAL"),

        // Davanagere (DVG)
        Train("56907", "Bhadra Passenger",      TrainType.LOCAL_PASSENGER.name, "DVG", "SME",
            routeStations = listOf("DVG","HRR","SME"), coachLayout = "STANDARD_LOCAL"),
        Train("56908", "Harihara Local",        TrainType.LOCAL_PASSENGER.name, "DVG", "UBL",
            routeStations = listOf("DVG","HRR","UBL"), coachLayout = "STANDARD_LOCAL"),
        Train("56909", "Chitradurga Passenger", TrainType.LOCAL_PASSENGER.name, "DVG", "SBC",
            routeStations = listOf("DVG","SBC"), coachLayout = "STANDARD_LOCAL")
    )

    /** Build station↔train cross-refs from the trains' routeStations. */
    fun buildCrossRefs(): List<StationTrainCrossRef> = trains.flatMap { t ->
        t.routeStations.map { StationTrainCrossRef(it, t.number) }
    }.distinct()
}
