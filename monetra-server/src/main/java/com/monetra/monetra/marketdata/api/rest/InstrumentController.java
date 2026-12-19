package com.monetra.monetra.marketdata.api.rest;

import com.monetra.monetra.marketdata.api.dto.CreateInstrumentRequest;
import com.monetra.monetra.marketdata.api.dto.InstrumentResponse;
import com.monetra.monetra.marketdata.api.dto.RefreshInstrumentPricesRequest;
import com.monetra.monetra.marketdata.api.dto.RefreshInstrumentPricesResponse;
import com.monetra.monetra.marketdata.api.dto.UpdateInstrumentRequest;
import com.monetra.monetra.marketdata.api.mapper.InstrumentApiMapper;
import com.monetra.monetra.marketdata.application.port.in.AddInstrumentCommand;
import com.monetra.monetra.marketdata.application.port.in.AddInstrumentUseCase;
import com.monetra.monetra.marketdata.application.port.in.ChangeInstrumentIconUseCase;
import com.monetra.monetra.marketdata.application.port.in.GetInstrumentIconUseCase;
import com.monetra.monetra.marketdata.application.port.in.GetInstrumentUseCase;
import com.monetra.monetra.marketdata.application.port.in.ListInstrumentsUseCase;
import com.monetra.monetra.marketdata.application.port.in.RefreshInstrumentPricesUseCase;
import com.monetra.monetra.marketdata.application.port.in.RemoveInstrumentIconUseCase;
import com.monetra.monetra.marketdata.application.port.in.RemoveInstrumentUseCase;
import com.monetra.monetra.marketdata.application.port.in.ReviseInstrumentCommand;
import com.monetra.monetra.marketdata.application.port.in.ReviseInstrumentUseCase;
import com.monetra.monetra.marketdata.domain.exception.InstrumentIconInvalidException;
import com.monetra.monetra.marketdata.domain.model.IconContent;
import com.monetra.monetra.marketdata.domain.model.InstrumentId;
import com.monetra.monetra.marketdata.domain.model.InstrumentName;
import com.monetra.monetra.marketdata.domain.model.InstrumentPrice;
import com.monetra.monetra.marketdata.domain.model.InstrumentType;
import com.monetra.monetra.shared.api.CurrentUserId;
import com.monetra.monetra.shared.domain.model.InstrumentCode;
import com.monetra.monetra.shared.domain.model.UserId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

/**
 * Stocks and cryptocurrencies of the current user (the old stock-company and refresh-price endpoints).
 */
@RestController
@RequestMapping("/api/instrument")
@RequiredArgsConstructor
public class InstrumentController {

    private final AddInstrumentUseCase addInstrumentUseCase;
    private final ReviseInstrumentUseCase reviseInstrumentUseCase;
    private final RemoveInstrumentUseCase removeInstrumentUseCase;
    private final RefreshInstrumentPricesUseCase refreshInstrumentPricesUseCase;
    private final ChangeInstrumentIconUseCase changeInstrumentIconUseCase;
    private final RemoveInstrumentIconUseCase removeInstrumentIconUseCase;
    private final GetInstrumentIconUseCase getInstrumentIconUseCase;
    private final GetInstrumentUseCase getInstrumentUseCase;
    private final ListInstrumentsUseCase listInstrumentsUseCase;
    private final InstrumentApiMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InstrumentResponse create(@CurrentUserId UserId userId,
                                     @Valid @RequestBody CreateInstrumentRequest request) {
        AddInstrumentCommand command = new AddInstrumentCommand(
                userId,
                request.market(),
                new InstrumentCode(request.code()),
                new InstrumentName(request.name()),
                InstrumentPrice.of(request.price(), request.currency()));
        return mapper.toResponse(addInstrumentUseCase.add(command));
    }

    @GetMapping("/{id}")
    public InstrumentResponse get(@CurrentUserId UserId userId, @PathVariable String id) {
        return mapper.toResponse(getInstrumentUseCase.get(userId, InstrumentId.of(id)));
    }

    /**
     * Instruments of the user ordered by name, optionally only stocks or only cryptocurrencies.
     */
    @GetMapping
    public List<InstrumentResponse> list(@CurrentUserId UserId userId,
                                         @RequestParam(required = false) InstrumentType type) {
        return mapper.toResponses(listInstrumentsUseCase.list(userId, type));
    }

    @PutMapping("/{id}")
    public InstrumentResponse update(@CurrentUserId UserId userId,
                                     @PathVariable String id,
                                     @Valid @RequestBody UpdateInstrumentRequest request) {
        ReviseInstrumentCommand command = new ReviseInstrumentCommand(
                userId,
                InstrumentId.of(id),
                request.market(),
                new InstrumentName(request.name()),
                InstrumentPrice.of(request.price(), request.currency()));
        return mapper.toResponse(reviseInstrumentUseCase.revise(command));
    }

    /**
     * Removes the instrument; attached investments keep their latest price and switch to a manual price.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@CurrentUserId UserId userId, @PathVariable String id) {
        removeInstrumentUseCase.remove(userId, InstrumentId.of(id));
    }

    /**
     * Fetches current market prices (Twelve Data, then the fallback providers of each market).
     */
    @PostMapping("/refresh-prices")
    public RefreshInstrumentPricesResponse refreshPrices(@CurrentUserId UserId userId,
                                                         @Valid @RequestBody RefreshInstrumentPricesRequest request) {
        List<InstrumentId> ids = request.ids().stream().map(InstrumentId::new).toList();
        return mapper.toResponse(refreshInstrumentPricesUseCase.refresh(userId, ids));
    }

    /**
     * Uploads the logo (multipart field {@code file}): PNG, JPEG or WEBP, at most 256 KB.
     */
    @PutMapping(path = "/{id}/icon", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public InstrumentResponse uploadIcon(@CurrentUserId UserId userId,
                                         @PathVariable String id,
                                         @RequestPart("file") MultipartFile file) {
        return mapper.toResponse(changeInstrumentIconUseCase.changeIcon(userId, InstrumentId.of(id), read(file)));
    }

    @DeleteMapping("/{id}/icon")
    public InstrumentResponse removeIcon(@CurrentUserId UserId userId, @PathVariable String id) {
        return mapper.toResponse(removeInstrumentIconUseCase.removeIcon(userId, InstrumentId.of(id)));
    }

    /**
     * Returns the logo. The URL from {@code iconUrl} changes with every upload, so the response can be cached.
     */
    @GetMapping("/{id}/icon")
    public ResponseEntity<byte[]> icon(@CurrentUserId UserId userId, @PathVariable String id) {
        IconContent icon = getInstrumentIconUseCase.getIcon(userId, InstrumentId.of(id));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(icon.contentType().mediaType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
                .header("X-Content-Type-Options", "nosniff")
                .body(icon.bytes());
    }

    private static IconContent read(MultipartFile file) {
        if (file.getSize() > IconContent.MAX_BYTES) {
            throw new InstrumentIconInvalidException("instrument.icon.too-large",
                    "Icon file must have at most " + IconContent.MAX_BYTES / 1024 + " KB");
        }
        try {
            return IconContent.of(file.getBytes());
        } catch (IOException ex) {
            throw new InstrumentIconInvalidException("instrument.icon.unreadable", "Icon file could not be read");
        }
    }
}
