package com.campustech.hub.service;

@Service
@RequiredArgsConstructor
public class WorkshopRatingService {

    private final WorkshopRepository workshopRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final WorkshopRatingRepository ratingRepository;
    private final UserRepository userRepository;

    public WorkshopRating createRating(
            Long workshopId,
            RatingRequest request,
            Long userId) {

        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Taller no encontrado"
                        )
                );

        if (workshop.getStatus() != WorkshopStatus.FINALIZADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se pueden calificar talleres finalizados"
            );
        }

        boolean enrolled = enrollmentRepository
                .existsByUserIdAndWorkshopId(userId, workshopId);

        if (!enrolled) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El usuario no estuvo inscrito en este taller"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Usuario no encontrado"
                        )
                );

        WorkshopRating rating = WorkshopRating.builder()
                .score(request.score())
                .comment(request.comment())
                .workshop(workshop)
                .user(user)
                .build();

        return ratingRepository.save(rating);
    }
}
