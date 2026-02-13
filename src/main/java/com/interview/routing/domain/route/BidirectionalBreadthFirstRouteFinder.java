package com.interview.routing.domain.route;

import com.interview.routing.domain.model.CountryCode;
import com.interview.routing.domain.model.CountryGraph;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BidirectionalBreadthFirstRouteFinder implements RouteFinder {

    @Override
    public Optional<RouteSearchResult> findRoute(CountryGraph graph, String origin, String destination) {
        String from = CountryCode.normalize(origin);
        String to = CountryCode.normalize(destination);

        if (from == null || to == null || !graph.containsCountry(from) || !graph.containsCountry(to)) {
            return Optional.empty();
        }

        if (from.equals(to)) {
            return Optional.of(new RouteSearchResult(List.of(from), 0));
        }

        Deque<String> forwardQueue = new ArrayDeque<>();
        Deque<String> backwardQueue = new ArrayDeque<>();
        Map<String, String> forwardParents = new HashMap<>();
        Map<String, String> backwardParents = new HashMap<>();

        forwardQueue.add(from);
        backwardQueue.add(to);
        forwardParents.put(from, null);
        backwardParents.put(to, null);

        int exploredNodes = 0;

        while (!forwardQueue.isEmpty() && !backwardQueue.isEmpty()) {
            ExpansionResult expansionResult;

            if (forwardQueue.size() <= backwardQueue.size()) {
                expansionResult = expandLayer(forwardQueue, forwardParents, backwardParents, graph);
            } else {
                expansionResult = expandLayer(backwardQueue, backwardParents, forwardParents, graph);
            }

            exploredNodes += expansionResult.exploredNodes();

            if (expansionResult.meetingNode() != null) {
                List<String> route = reconstructRoute(
                    expansionResult.meetingNode(),
                    forwardParents,
                    backwardParents
                );
                return Optional.of(new RouteSearchResult(route, exploredNodes));
            }
        }

        return Optional.empty();
    }

    private static ExpansionResult expandLayer(
        Deque<String> queue,
        Map<String, String> thisSideParents,
        Map<String, String> otherSideParents,
        CountryGraph graph
    ) {
        int levelSize = queue.size();
        int exploredNodes = 0;

        for (int i = 0; i < levelSize; i++) {
            String current = queue.poll();
            exploredNodes++;

            for (String neighbor : graph.neighborsOf(current)) {
                if (thisSideParents.containsKey(neighbor)) {
                    continue;
                }

                thisSideParents.put(neighbor, current);

                if (otherSideParents.containsKey(neighbor)) {
                    return new ExpansionResult(neighbor, exploredNodes);
                }

                queue.add(neighbor);
            }
        }

        return new ExpansionResult(null, exploredNodes);
    }

    private static List<String> reconstructRoute(
        String meetingNode,
        Map<String, String> forwardParents,
        Map<String, String> backwardParents
    ) {
        LinkedList<String> route = new LinkedList<>();

        String current = meetingNode;
        while (current != null) {
            route.addFirst(current);
            current = forwardParents.get(current);
        }

        current = backwardParents.get(meetingNode);
        while (current != null) {
            route.addLast(current);
            current = backwardParents.get(current);
        }

        return route;
    }

    private record ExpansionResult(String meetingNode, int exploredNodes) {
    }
}
